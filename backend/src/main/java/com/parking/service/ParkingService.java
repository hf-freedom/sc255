package com.parking.service;

import com.parking.model.*;
import com.parking.storage.ParkingStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ParkingService {
    @Autowired
    private ParkingStorage storage;

    @Autowired
    private ParkingSpaceService spaceService;

    @Autowired
    private BillingService billingService;

    @Autowired
    private ReservationService reservationService;

    public ApiResponse<ParkingSpace> vehicleEntry(String plateNumber, String type, String parkingType,
                                                   boolean isNewEnergy, boolean isFixedUser, double discount) {
        Blacklist blacklistItem = storage.getBlacklist().get(plateNumber);
        if (blacklistItem != null && blacklistItem.isActive()) {
            blacklistItem.setBlockCount(blacklistItem.getBlockCount() + 1);
            return ApiResponse.error(403, "车辆在黑名单中，禁止入场：" + blacklistItem.getReason());
        }
        Vehicle vehicle = findVehicleByPlateNumber(plateNumber);
        if (vehicle == null) {
            vehicle = new Vehicle(plateNumber, type, parkingType);
            vehicle.setId(storage.generateId());
            vehicle.setNewEnergy(isNewEnergy);
            vehicle.setFixedUser(isFixedUser);
            vehicle.setDiscount(discount);
            storage.getVehicles().put(vehicle.getId(), vehicle);
        }
        if ("parking".equals(vehicle.getStatus())) {
            return ApiResponse.error(400, "车辆已在场内");
        }
        vehicle.setDiscount(discount);
        Reservation reservation = reservationService.getReservationByPlateNumber(plateNumber);
        ParkingSpace assignedSpace;
        if (reservation != null) {
            assignedSpace = spaceService.getSpaceById(reservation.getSpaceId());
            reservation.setStatus("used");
        } else {
            assignedSpace = spaceService.assignSpace(vehicle);
        }
        if (assignedSpace == null) {
            return ApiResponse.error(503, "没有可用车位");
        }
        vehicle.setStatus("parking");
        vehicle.setEntryTime(new Date());
        vehicle.setCurrentSpaceId(assignedSpace.getId());
        spaceService.occupySpace(assignedSpace.getId(), vehicle.getId());
        storage.incrementTodayEntryCount();
        return ApiResponse.success("入场成功", assignedSpace);
    }

    public ApiResponse<ParkingRecord> vehicleExit(String plateNumber) {
        Vehicle vehicle = findVehicleByPlateNumber(plateNumber);
        if (vehicle == null || !"parking".equals(vehicle.getStatus())) {
            return ApiResponse.error(400, "车辆不在场内");
        }
        Date exitTime = new Date();
        long durationMinutes = billingService.getDurationMinutes(vehicle.getEntryTime(), exitTime);
        double baseFee = billingService.calculateFee(vehicle.getEntryTime(), exitTime,
                vehicle.getParkingType(), vehicle.getDiscount());
        double overtimeFee = billingService.calculateOvertimeFee(vehicle.getEntryTime(), exitTime,
                vehicle.getParkingType());
        double totalFee = baseFee + overtimeFee;
        ParkingRecord record = new ParkingRecord();
        record.setId(storage.generateId());
        record.setVehicleId(vehicle.getId());
        record.setPlateNumber(plateNumber);
        record.setSpaceId(vehicle.getCurrentSpaceId());
        record.setEntryTime(vehicle.getEntryTime());
        record.setExitTime(exitTime);
        record.setDurationMinutes(durationMinutes);
        record.setBaseFee(baseFee);
        record.setOvertimeFee(overtimeFee);
        record.setDiscount(vehicle.getDiscount());
        record.setTotalFee(totalFee);
        record.setParkingType(vehicle.getParkingType());
        record.setStatus("completed");
        storage.getRecords().put(record.getId(), record);
        spaceService.releaseSpace(vehicle.getCurrentSpaceId());
        vehicle.setStatus("outside");
        vehicle.setExitTime(exitTime);
        vehicle.setCurrentSpaceId(null);
        storage.incrementTodayExitCount();
        storage.addTodayRevenue(totalFee);
        if (overtimeFee > 0) {
            storage.incrementOvertimeCount();
        }
        return ApiResponse.success("出场成功", record);
    }

    private Vehicle findVehicleByPlateNumber(String plateNumber) {
        for (Vehicle vehicle : storage.getVehicles().values()) {
            if (vehicle.getPlateNumber().equals(plateNumber)) {
                return vehicle;
            }
        }
        return null;
    }

    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(storage.getVehicles().values());
    }

    public List<ParkingRecord> getAllRecords() {
        return new ArrayList<>(storage.getRecords().values());
    }
}
