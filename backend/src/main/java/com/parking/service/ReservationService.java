package com.parking.service;

import com.parking.model.ParkingSpace;
import com.parking.model.Reservation;
import com.parking.model.Vehicle;
import com.parking.storage.ParkingStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ReservationService {
    @Autowired
    private ParkingStorage storage;

    @Autowired
    private ParkingSpaceService spaceService;

    private static final int RESERVE_EXPIRE_MINUTES = 30;

    public Reservation createReservation(Vehicle vehicle, Date expectedEntryTime) {
        ParkingSpace space = spaceService.assignSpace(vehicle);
        if (space == null) {
            return null;
        }
        Reservation reservation = new Reservation();
        reservation.setId(storage.generateId());
        reservation.setVehicleId(vehicle.getId());
        reservation.setPlateNumber(vehicle.getPlateNumber());
        reservation.setSpaceId(space.getId());
        reservation.setReserveTime(new Date());
        reservation.setExpectedEntryTime(expectedEntryTime);
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, RESERVE_EXPIRE_MINUTES);
        reservation.setExpireTime(calendar.getTime());
        reservation.setStatus("active");
        reservation.setExpired(false);
        storage.getReservations().put(reservation.getId(), reservation);
        space.setReserved(true);
        space.setReservedVehicleId(vehicle.getId());
        space.setReserveTime(new Date());
        space.setReserveExpireTime(calendar.getTime());
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = storage.getReservations().get(reservationId);
        if (reservation != null) {
            reservation.setStatus("cancelled");
            ParkingSpace space = storage.getSpaces().get(reservation.getSpaceId());
            if (space != null) {
                space.setReserved(false);
                space.setReservedVehicleId(null);
                space.setReserveExpireTime(null);
            }
        }
    }

    public void checkAndReleaseExpiredReservations() {
        Date now = new Date();
        for (Reservation reservation : storage.getReservations().values()) {
            if ("active".equals(reservation.getStatus()) && !reservation.isExpired()
                    && now.after(reservation.getExpireTime())) {
                reservation.setExpired(true);
                reservation.setStatus("expired");
                ParkingSpace space = storage.getSpaces().get(reservation.getSpaceId());
                if (space != null) {
                    space.setReserved(false);
                    space.setReservedVehicleId(null);
                    space.setReserveExpireTime(null);
                }
            }
        }
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(storage.getReservations().values());
    }

    public Reservation getReservationByPlateNumber(String plateNumber) {
        for (Reservation reservation : storage.getReservations().values()) {
            if (reservation.getPlateNumber().equals(plateNumber) && "active".equals(reservation.getStatus())) {
                return reservation;
            }
        }
        return null;
    }
}
