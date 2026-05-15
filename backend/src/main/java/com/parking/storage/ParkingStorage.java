package com.parking.storage;

import com.parking.model.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ParkingStorage {
    private final Map<String, ParkingSpace> spaces = new ConcurrentHashMap<>();
    private final Map<String, Vehicle> vehicles = new ConcurrentHashMap<>();
    private final Map<String, Reservation> reservations = new ConcurrentHashMap<>();
    private final Map<String, ParkingRecord> records = new ConcurrentHashMap<>();
    private final Map<String, Blacklist> blacklist = new ConcurrentHashMap<>();
    private final List<ParkingStats> statsHistory = new ArrayList<>();

    private int todayEntryCount = 0;
    private int todayExitCount = 0;
    private double todayRevenue = 0;
    private int overtimeCount = 0;

    @PostConstruct
    public void init() {
        initializeSpaces();
    }

    private void initializeSpaces() {
        String[] zones = {"A", "B", "C", "D"};
        String[] types = {"small", "medium", "large"};
        int count = 1;

        for (String zone : zones) {
            for (int i = 1; i <= 15; i++) {
                String spaceId = zone + String.format("%03d", i);
                String type = types[(count++ % 3)];
                ParkingSpace space = new ParkingSpace(spaceId, zone, type);

                if (zone.equals("A") && i <= 5) {
                    space.setSpecial(true);
                    space.setSpecialType("new_energy");
                }
                if (zone.equals("D") && i <= 5) {
                    space.setSpecial(true);
                    space.setSpecialType("fixed_user");
                }

                spaces.put(spaceId, space);
            }
        }
    }

    public Map<String, ParkingSpace> getSpaces() {
        return spaces;
    }

    public Map<String, Vehicle> getVehicles() {
        return vehicles;
    }

    public Map<String, Reservation> getReservations() {
        return reservations;
    }

    public Map<String, ParkingRecord> getRecords() {
        return records;
    }

    public Map<String, Blacklist> getBlacklist() {
        return blacklist;
    }

    public List<ParkingStats> getStatsHistory() {
        return statsHistory;
    }

    public int getTodayEntryCount() {
        return todayEntryCount;
    }

    public void incrementTodayEntryCount() {
        this.todayEntryCount++;
    }

    public int getTodayExitCount() {
        return todayExitCount;
    }

    public void incrementTodayExitCount() {
        this.todayExitCount++;
    }

    public double getTodayRevenue() {
        return todayRevenue;
    }

    public void addTodayRevenue(double amount) {
        this.todayRevenue += amount;
    }

    public int getOvertimeCount() {
        return overtimeCount;
    }

    public void incrementOvertimeCount() {
        this.overtimeCount++;
    }

    public void resetDailyStats() {
        this.todayEntryCount = 0;
        this.todayExitCount = 0;
        this.todayRevenue = 0;
        this.overtimeCount = 0;
    }

    public String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
