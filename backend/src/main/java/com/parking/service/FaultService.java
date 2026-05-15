package com.parking.service;

import com.parking.model.ParkingSpace;
import com.parking.model.Reservation;
import com.parking.storage.ParkingStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FaultService {
    @Autowired
    private ParkingStorage storage;

    @Autowired
    private ParkingSpaceService spaceService;

    public List<Reservation> reportSpaceFault(String spaceId, String reason) {
        List<Reservation> affectedReservations = new ArrayList<>();
        ParkingSpace space = spaceService.getSpaceById(spaceId);
        if (space == null) {
            return affectedReservations;
        }
        spaceService.setSpaceFault(spaceId, reason);
        for (Reservation reservation : storage.getReservations().values()) {
            if (reservation.getSpaceId().equals(spaceId) && "active".equals(reservation.getStatus())) {
                affectedReservations.add(reservation);
                reservation.setStatus("migrated");
                reservation.setOriginalSpaceId(spaceId);
                ParkingSpace newSpace = findAlternativeSpace(space);
                if (newSpace != null) {
                    newSpace.setReserved(true);
                    newSpace.setReservedVehicleId(reservation.getVehicleId());
                    newSpace.setReserveTime(space.getReserveTime());
                    newSpace.setReserveExpireTime(space.getReserveExpireTime());
                    reservation.setSpaceId(newSpace.getId());
                }
            }
        }
        return affectedReservations;
    }

    private ParkingSpace findAlternativeSpace(ParkingSpace faultSpace) {
        for (ParkingSpace space : storage.getSpaces().values()) {
            if (!space.isFault() && !space.isReserved() && "available".equals(space.getStatus())
                    && space.getType().equals(faultSpace.getType())) {
                if (!space.isSpecial() || faultSpace.isSpecial() &&
                        space.getSpecialType().equals(faultSpace.getSpecialType())) {
                    return space;
                }
            }
        }
        return null;
    }

    public void fixSpaceFault(String spaceId) {
        spaceService.fixSpaceFault(spaceId);
    }
}
