package com.parking.service;

import com.parking.model.ParkingSpace;
import com.parking.model.Vehicle;
import com.parking.storage.ParkingStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ParkingSpaceService {
    @Autowired
    private ParkingStorage storage;

    public List<ParkingSpace> getAllSpaces() {
        return new ArrayList<>(storage.getSpaces().values());
    }

    public ParkingSpace getSpaceById(String id) {
        return storage.getSpaces().get(id);
    }

    public ParkingSpace assignSpace(Vehicle vehicle) {
        List<ParkingSpace> availableSpaces = findAvailableSpaces(vehicle);
        if (availableSpaces.isEmpty()) {
            return null;
        }
        return availableSpaces.get(0);
    }

    public List<ParkingSpace> findAvailableSpaces(Vehicle vehicle) {
        List<ParkingSpace> result = new ArrayList<>();
        for (ParkingSpace space : storage.getSpaces().values()) {
            if (space.isFault() || space.isReserved() || !space.getStatus().equals("available")) {
                continue;
            }
            if (!canUseSpace(vehicle, space)) {
                continue;
            }
            result.add(space);
        }
        result.sort(Comparator.comparing(ParkingSpace::getZone).thenComparing(ParkingSpace::getId));
        return result;
    }

    private boolean canUseSpace(Vehicle vehicle, ParkingSpace space) {
        if (space.isSpecial()) {
            if ("new_energy".equals(space.getSpecialType())) {
                return vehicle.isNewEnergy();
            }
            if ("fixed_user".equals(space.getSpecialType())) {
                return vehicle.isFixedUser();
            }
        }
        return true;
    }

    public void occupySpace(String spaceId, String vehicleId) {
        ParkingSpace space = storage.getSpaces().get(spaceId);
        if (space != null) {
            space.setStatus("occupied");
            space.setAssignedVehicleId(vehicleId);
            space.setOccupyTime(new Date());
            space.setReserved(false);
            space.setReservedVehicleId(null);
            space.setReserveExpireTime(null);
        }
    }

    public void releaseSpace(String spaceId) {
        ParkingSpace space = storage.getSpaces().get(spaceId);
        if (space != null) {
            space.setStatus("available");
            space.setAssignedVehicleId(null);
            space.setOccupyTime(null);
        }
    }

    public void setSpaceFault(String spaceId, String reason) {
        ParkingSpace space = storage.getSpaces().get(spaceId);
        if (space != null) {
            space.setFault(true);
            space.setFaultReason(reason);
            space.setStatus("fault");
        }
    }

    public void fixSpaceFault(String spaceId) {
        ParkingSpace space = storage.getSpaces().get(spaceId);
        if (space != null) {
            space.setFault(false);
            space.setFaultReason(null);
            space.setStatus("available");
        }
    }

    public Map<String, Integer> getSpaceStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        int total = 0, available = 0, occupied = 0, reserved = 0, fault = 0;
        for (ParkingSpace space : storage.getSpaces().values()) {
            total++;
            if (space.isFault()) {
                fault++;
            } else if (space.isReserved()) {
                reserved++;
            } else if ("occupied".equals(space.getStatus())) {
                occupied++;
            } else {
                available++;
            }
        }
        stats.put("total", total);
        stats.put("available", available);
        stats.put("occupied", occupied);
        stats.put("reserved", reserved);
        stats.put("fault", fault);
        return stats;
    }
}
