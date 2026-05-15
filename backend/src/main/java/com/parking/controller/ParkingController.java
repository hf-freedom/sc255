package com.parking.controller;

import com.parking.model.*;
import com.parking.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parking")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class ParkingController {
    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingSpaceService spaceService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private BlacklistService blacklistService;

    @Autowired
    private FaultService faultService;

    @Autowired
    private StatisticsService statisticsService;

    @PostMapping("/entry")
    public ApiResponse<ParkingSpace> vehicleEntry(@RequestBody Map<String, Object> request) {
        String plateNumber = (String) request.get("plateNumber");
        String type = (String) request.getOrDefault("type", "car");
        String parkingType = (String) request.getOrDefault("parkingType", "temporary");
        boolean isNewEnergy = (boolean) request.getOrDefault("isNewEnergy", false);
        boolean isFixedUser = (boolean) request.getOrDefault("isFixedUser", false);
        double discount = request.get("discount") != null ? ((Number) request.get("discount")).doubleValue() : 0.0;
        return parkingService.vehicleEntry(plateNumber, type, parkingType, isNewEnergy, isFixedUser, discount);
    }

    @PostMapping("/exit")
    public ApiResponse<ParkingRecord> vehicleExit(@RequestBody Map<String, String> request) {
        String plateNumber = request.get("plateNumber");
        return parkingService.vehicleExit(plateNumber);
    }

    @GetMapping("/spaces")
    public ApiResponse<List<ParkingSpace>> getAllSpaces() {
        return ApiResponse.success(spaceService.getAllSpaces());
    }

    @GetMapping("/spaces/{id}")
    public ApiResponse<ParkingSpace> getSpaceById(@PathVariable String id) {
        ParkingSpace space = spaceService.getSpaceById(id);
        if (space == null) {
            return ApiResponse.error("车位不存在");
        }
        return ApiResponse.success(space);
    }

    @GetMapping("/spaces/stats")
    public ApiResponse<Map<String, Integer>> getSpaceStats() {
        return ApiResponse.success(spaceService.getSpaceStatistics());
    }

    @PostMapping("/reservation")
    public ApiResponse<Reservation> createReservation(@RequestBody Map<String, Object> request) {
        String plateNumber = (String) request.get("plateNumber");
        String type = (String) request.getOrDefault("type", "car");
        String parkingType = (String) request.getOrDefault("parkingType", "temporary");
        boolean isNewEnergy = (boolean) request.getOrDefault("isNewEnergy", false);
        boolean isFixedUser = (boolean) request.getOrDefault("isFixedUser", false);

        Vehicle vehicle = new Vehicle(plateNumber, type, parkingType);
        vehicle.setId("temp_" + System.currentTimeMillis());
        vehicle.setNewEnergy(isNewEnergy);
        vehicle.setFixedUser(isFixedUser);

        Date expectedEntryTime = new Date();
        Reservation reservation = reservationService.createReservation(vehicle, expectedEntryTime);
        if (reservation == null) {
            return ApiResponse.error("没有可用车位");
        }
        return ApiResponse.success("预约成功", reservation);
    }

    @DeleteMapping("/reservation/{id}")
    public ApiResponse<Void> cancelReservation(@PathVariable String id) {
        reservationService.cancelReservation(id);
        return ApiResponse.success("取消成功", null);
    }

    @GetMapping("/reservations")
    public ApiResponse<List<Reservation>> getAllReservations() {
        return ApiResponse.success(reservationService.getAllReservations());
    }

    @PostMapping("/blacklist")
    public ApiResponse<Blacklist> addToBlacklist(@RequestBody Map<String, String> request) {
        String plateNumber = request.get("plateNumber");
        String reason = request.getOrDefault("reason", "");
        String operator = request.getOrDefault("operator", "system");
        Blacklist item = blacklistService.addToBlacklist(plateNumber, reason, operator);
        return ApiResponse.success("添加成功", item);
    }

    @DeleteMapping("/blacklist/{plateNumber}")
    public ApiResponse<Void> removeFromBlacklist(@PathVariable String plateNumber) {
        blacklistService.removeFromBlacklist(plateNumber);
        return ApiResponse.success("移除成功", null);
    }

    @GetMapping("/blacklist")
    public ApiResponse<List<Blacklist>> getAllBlacklist() {
        return ApiResponse.success(blacklistService.getAllBlacklist());
    }

    @PostMapping("/fault")
    public ApiResponse<List<Reservation>> reportSpaceFault(@RequestBody Map<String, String> request) {
        String spaceId = request.get("spaceId");
        String reason = request.getOrDefault("reason", "设备故障");
        List<Reservation> affectedReservations = faultService.reportSpaceFault(spaceId, reason);
        return ApiResponse.success("故障已上报", affectedReservations);
    }

    @PutMapping("/fault/{spaceId}/fix")
    public ApiResponse<Void> fixSpaceFault(@PathVariable String spaceId) {
        faultService.fixSpaceFault(spaceId);
        return ApiResponse.success("故障已修复", null);
    }

    @GetMapping("/statistics")
    public ApiResponse<ParkingStats> getStatistics() {
        return ApiResponse.success(statisticsService.getCurrentStats());
    }

    @GetMapping("/vehicles")
    public ApiResponse<List<Vehicle>> getAllVehicles() {
        return ApiResponse.success(parkingService.getAllVehicles());
    }

    @GetMapping("/records")
    public ApiResponse<List<ParkingRecord>> getAllRecords() {
        return ApiResponse.success(parkingService.getAllRecords());
    }
}
