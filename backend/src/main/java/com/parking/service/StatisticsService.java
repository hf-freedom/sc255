package com.parking.service;

import com.parking.model.ParkingSpace;
import com.parking.model.ParkingStats;
import com.parking.model.ParkingRecord;
import com.parking.storage.ParkingStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatisticsService {
    @Autowired
    private ParkingStorage storage;

    public ParkingStats getCurrentStats() {
        ParkingStats stats = new ParkingStats();
        stats.setStatTime(new Date());

        Map<String, Integer> spaceStats = getSpaceCounts();
        stats.setTotalSpaces(spaceStats.get("total"));
        stats.setOccupiedSpaces(spaceStats.get("occupied"));
        stats.setAvailableSpaces(spaceStats.get("available"));
        stats.setReservedSpaces(spaceStats.get("reserved"));
        stats.setFaultSpaces(spaceStats.get("fault"));

        if (spaceStats.get("total") > 0) {
            double utilization = (double) spaceStats.get("occupied") / spaceStats.get("total") * 100;
            stats.setUtilizationRate(Math.round(utilization * 100) / 100.0);
        }

        stats.setTodayEntryCount(storage.getTodayEntryCount());
        stats.setTodayExitCount(storage.getTodayExitCount());
        stats.setTodayRevenue(Math.round(storage.getTodayRevenue() * 100) / 100.0);
        stats.setOvertimeCount(storage.getOvertimeCount());

        stats.setZoneUsage(calculateZoneUsage());
        stats.setRevenueByType(calculateRevenueByType());

        return stats;
    }

    private Map<String, Integer> getSpaceCounts() {
        Map<String, Integer> counts = new HashMap<>();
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
        counts.put("total", total);
        counts.put("available", available);
        counts.put("occupied", occupied);
        counts.put("reserved", reserved);
        counts.put("fault", fault);
        return counts;
    }

    private Map<String, Integer> calculateZoneUsage() {
        Map<String, Integer> zoneUsage = new HashMap<>();
        for (ParkingSpace space : storage.getSpaces().values()) {
            String zone = space.getZone();
            zoneUsage.put(zone, zoneUsage.getOrDefault(zone, 0) + 1);
        }
        return zoneUsage;
    }

    private Map<String, Double> calculateRevenueByType() {
        Map<String, Double> revenueByType = new HashMap<>();
        revenueByType.put("temporary", 0.0);
        revenueByType.put("monthly", 0.0);
        for (ParkingRecord record : storage.getRecords().values()) {
            String type = "temporary".equals(record.getParkingType()) ? "temporary" : "monthly";
            revenueByType.put(type, revenueByType.get(type) + record.getTotalFee());
        }
        return revenueByType;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void resetDailyStatistics() {
        storage.resetDailyStats();
    }

    @Scheduled(cron = "0 */5 * * * ?")
    public void recordStatisticsSnapshot() {
        ParkingStats stats = getCurrentStats();
        storage.getStatsHistory().add(stats);
        if (storage.getStatsHistory().size() > 1000) {
            storage.getStatsHistory().remove(0);
        }
    }
}
