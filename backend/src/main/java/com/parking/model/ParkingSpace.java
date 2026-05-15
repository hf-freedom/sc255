package com.parking.model;

import java.util.Date;

public class ParkingSpace {
    private String id;
    private String zone;
    private String type;
    private String status;
    private String assignedVehicleId;
    private Date occupyTime;
    private boolean isFault;
    private String faultReason;
    private boolean isReserved;
    private String reservedVehicleId;
    private Date reserveTime;
    private Date reserveExpireTime;
    private boolean isSpecial;
    private String specialType;

    public ParkingSpace() {
    }

    public ParkingSpace(String id, String zone, String type) {
        this.id = id;
        this.zone = zone;
        this.type = type;
        this.status = "available";
        this.isFault = false;
        this.isReserved = false;
        this.isSpecial = false;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAssignedVehicleId() { return assignedVehicleId; }
    public void setAssignedVehicleId(String assignedVehicleId) { this.assignedVehicleId = assignedVehicleId; }
    public Date getOccupyTime() { return occupyTime; }
    public void setOccupyTime(Date occupyTime) { this.occupyTime = occupyTime; }
    public boolean isFault() { return isFault; }
    public void setFault(boolean fault) { isFault = fault; }
    public String getFaultReason() { return faultReason; }
    public void setFaultReason(String faultReason) { this.faultReason = faultReason; }
    public boolean isReserved() { return isReserved; }
    public void setReserved(boolean reserved) { isReserved = reserved; }
    public String getReservedVehicleId() { return reservedVehicleId; }
    public void setReservedVehicleId(String reservedVehicleId) { this.reservedVehicleId = reservedVehicleId; }
    public Date getReserveTime() { return reserveTime; }
    public void setReserveTime(Date reserveTime) { this.reserveTime = reserveTime; }
    public Date getReserveExpireTime() { return reserveExpireTime; }
    public void setReserveExpireTime(Date reserveExpireTime) { this.reserveExpireTime = reserveExpireTime; }
    public boolean isSpecial() { return isSpecial; }
    public void setSpecial(boolean special) { isSpecial = special; }
    public String getSpecialType() { return specialType; }
    public void setSpecialType(String specialType) { this.specialType = specialType; }
}
