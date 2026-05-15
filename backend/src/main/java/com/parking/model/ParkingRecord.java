package com.parking.model;

import java.util.Date;

public class ParkingRecord {
    private String id;
    private String vehicleId;
    private String plateNumber;
    private String spaceId;
    private Date entryTime;
    private Date exitTime;
    private long durationMinutes;
    private double baseFee;
    private double overtimeFee;
    private double discount;
    private double totalFee;
    private String parkingType;
    private String status;

    public ParkingRecord() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getSpaceId() { return spaceId; }
    public void setSpaceId(String spaceId) { this.spaceId = spaceId; }
    public Date getEntryTime() { return entryTime; }
    public void setEntryTime(Date entryTime) { this.entryTime = entryTime; }
    public Date getExitTime() { return exitTime; }
    public void setExitTime(Date exitTime) { this.exitTime = exitTime; }
    public long getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(long durationMinutes) { this.durationMinutes = durationMinutes; }
    public double getBaseFee() { return baseFee; }
    public void setBaseFee(double baseFee) { this.baseFee = baseFee; }
    public double getOvertimeFee() { return overtimeFee; }
    public void setOvertimeFee(double overtimeFee) { this.overtimeFee = overtimeFee; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public double getTotalFee() { return totalFee; }
    public void setTotalFee(double totalFee) { this.totalFee = totalFee; }
    public String getParkingType() { return parkingType; }
    public void setParkingType(String parkingType) { this.parkingType = parkingType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
