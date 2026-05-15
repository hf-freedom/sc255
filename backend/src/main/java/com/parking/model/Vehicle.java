package com.parking.model;

import java.util.Date;

public class Vehicle {
    private String id;
    private String plateNumber;
    private String type;
    private String parkingType;
    private String size;
    private boolean isNewEnergy;
    private boolean isFixedUser;
    private String currentSpaceId;
    private Date entryTime;
    private Date exitTime;
    private String status;
    private String ownerName;
    private String ownerPhone;
    private Double monthEndTime;
    private double totalFee;
    private double discount;

    public Vehicle() {
    }

    public Vehicle(String plateNumber, String type, String parkingType) {
        this.plateNumber = plateNumber;
        this.type = type;
        this.parkingType = parkingType;
        this.status = "outside";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getParkingType() { return parkingType; }
    public void setParkingType(String parkingType) { this.parkingType = parkingType; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public boolean isNewEnergy() { return isNewEnergy; }
    public void setNewEnergy(boolean newEnergy) { isNewEnergy = newEnergy; }
    public boolean isFixedUser() { return isFixedUser; }
    public void setFixedUser(boolean fixedUser) { isFixedUser = fixedUser; }
    public String getCurrentSpaceId() { return currentSpaceId; }
    public void setCurrentSpaceId(String currentSpaceId) { this.currentSpaceId = currentSpaceId; }
    public Date getEntryTime() { return entryTime; }
    public void setEntryTime(Date entryTime) { this.entryTime = entryTime; }
    public Date getExitTime() { return exitTime; }
    public void setExitTime(Date exitTime) { this.exitTime = exitTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
    public Double getMonthEndTime() { return monthEndTime; }
    public void setMonthEndTime(Double monthEndTime) { this.monthEndTime = monthEndTime; }
    public double getTotalFee() { return totalFee; }
    public void setTotalFee(double totalFee) { this.totalFee = totalFee; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
}
