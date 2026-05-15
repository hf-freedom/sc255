package com.parking.model;

import java.util.Date;

public class Reservation {
    private String id;
    private String vehicleId;
    private String plateNumber;
    private String spaceId;
    private String originalSpaceId;
    private Date reserveTime;
    private Date expectedEntryTime;
    private Date expireTime;
    private String status;
    private boolean isExpired;

    public Reservation() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getSpaceId() { return spaceId; }
    public void setSpaceId(String spaceId) { this.spaceId = spaceId; }
    public String getOriginalSpaceId() { return originalSpaceId; }
    public void setOriginalSpaceId(String originalSpaceId) { this.originalSpaceId = originalSpaceId; }
    public Date getReserveTime() { return reserveTime; }
    public void setReserveTime(Date reserveTime) { this.reserveTime = reserveTime; }
    public Date getExpectedEntryTime() { return expectedEntryTime; }
    public void setExpectedEntryTime(Date expectedEntryTime) { this.expectedEntryTime = expectedEntryTime; }
    public Date getExpireTime() { return expireTime; }
    public void setExpireTime(Date expireTime) { this.expireTime = expireTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isExpired() { return isExpired; }
    public void setExpired(boolean expired) { isExpired = expired; }
}
