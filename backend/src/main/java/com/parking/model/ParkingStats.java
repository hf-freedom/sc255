package com.parking.model;

import java.util.Date;
import java.util.Map;

public class ParkingStats {
    private Date statTime;
    private int totalSpaces;
    private int occupiedSpaces;
    private int availableSpaces;
    private int reservedSpaces;
    private int faultSpaces;
    private double utilizationRate;
    private int todayEntryCount;
    private int todayExitCount;
    private double todayRevenue;
    private int overtimeCount;
    private Map<String, Integer> zoneUsage;
    private Map<String, Double> revenueByType;

    public ParkingStats() {
    }

    public Date getStatTime() { return statTime; }
    public void setStatTime(Date statTime) { this.statTime = statTime; }
    public int getTotalSpaces() { return totalSpaces; }
    public void setTotalSpaces(int totalSpaces) { this.totalSpaces = totalSpaces; }
    public int getOccupiedSpaces() { return occupiedSpaces; }
    public void setOccupiedSpaces(int occupiedSpaces) { this.occupiedSpaces = occupiedSpaces; }
    public int getAvailableSpaces() { return availableSpaces; }
    public void setAvailableSpaces(int availableSpaces) { this.availableSpaces = availableSpaces; }
    public int getReservedSpaces() { return reservedSpaces; }
    public void setReservedSpaces(int reservedSpaces) { this.reservedSpaces = reservedSpaces; }
    public int getFaultSpaces() { return faultSpaces; }
    public void setFaultSpaces(int faultSpaces) { this.faultSpaces = faultSpaces; }
    public double getUtilizationRate() { return utilizationRate; }
    public void setUtilizationRate(double utilizationRate) { this.utilizationRate = utilizationRate; }
    public int getTodayEntryCount() { return todayEntryCount; }
    public void setTodayEntryCount(int todayEntryCount) { this.todayEntryCount = todayEntryCount; }
    public int getTodayExitCount() { return todayExitCount; }
    public void setTodayExitCount(int todayExitCount) { this.todayExitCount = todayExitCount; }
    public double getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(double todayRevenue) { this.todayRevenue = todayRevenue; }
    public int getOvertimeCount() { return overtimeCount; }
    public void setOvertimeCount(int overtimeCount) { this.overtimeCount = overtimeCount; }
    public Map<String, Integer> getZoneUsage() { return zoneUsage; }
    public void setZoneUsage(Map<String, Integer> zoneUsage) { this.zoneUsage = zoneUsage; }
    public Map<String, Double> getRevenueByType() { return revenueByType; }
    public void setRevenueByType(Map<String, Double> revenueByType) { this.revenueByType = revenueByType; }
}
