package com.parking.model;

import java.util.Date;

public class Blacklist {
    private String id;
    private String plateNumber;
    private String reason;
    private Date createTime;
    private Date expireTime;
    private int blockCount;
    private String operator;
    private boolean isActive;

    public Blacklist() {
    }

    public Blacklist(String plateNumber, String reason) {
        this.plateNumber = plateNumber;
        this.reason = reason;
        this.createTime = new Date();
        this.isActive = true;
        this.blockCount = 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getExpireTime() { return expireTime; }
    public void setExpireTime(Date expireTime) { this.expireTime = expireTime; }
    public int getBlockCount() { return blockCount; }
    public void setBlockCount(int blockCount) { this.blockCount = blockCount; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
