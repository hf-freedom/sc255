package com.parking.service;

import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class BillingService {
    private static final double TEMP_RATE_PER_HOUR = 10.0;
    private static final double MONTHLY_FEE = 300.0;
    private static final double OVERTIME_RATE = 15.0;
    private static final int FREE_MINUTES = 30;
    private static final int MAX_DAILY_FEE = 80;

    public double calculateFee(Date entryTime, Date exitTime, String parkingType, double discount) {
        long durationMinutes = getDurationMinutes(entryTime, exitTime);
        if (durationMinutes <= FREE_MINUTES) {
            return 0;
        }
        double baseFee = 0;
        if ("monthly".equals(parkingType)) {
            baseFee = 0;
        } else {
            long hours = (durationMinutes - FREE_MINUTES + 59) / 60;
            baseFee = hours * TEMP_RATE_PER_HOUR;
            if (baseFee > MAX_DAILY_FEE) {
                baseFee = MAX_DAILY_FEE;
            }
        }
        double finalFee = baseFee * (1 - discount);
        return Math.max(0, finalFee);
    }

    public double calculateOvertimeFee(Date entryTime, Date exitTime, String parkingType) {
        if ("monthly".equals(parkingType)) {
            long durationMinutes = getDurationMinutes(entryTime, exitTime);
            long maxMonthlyMinutes = 24 * 60;
            if (durationMinutes > maxMonthlyMinutes) {
                long overtimeMinutes = durationMinutes - maxMonthlyMinutes;
                long overtimeHours = (overtimeMinutes + 59) / 60;
                return overtimeHours * OVERTIME_RATE;
            }
        }
        return 0;
    }

    public long getOvertimeMinutes(Date entryTime, Date exitTime, String parkingType) {
        if ("monthly".equals(parkingType)) {
            long durationMinutes = getDurationMinutes(entryTime, exitTime);
            long maxMonthlyMinutes = 24 * 60;
            return Math.max(0, durationMinutes - maxMonthlyMinutes);
        }
        return 0;
    }

    public double getOvertimeRate() {
        return OVERTIME_RATE;
    }

    public long getDurationMinutes(Date start, Date end) {
        return (end.getTime() - start.getTime()) / (1000 * 60);
    }

    public double getTempRatePerHour() {
        return TEMP_RATE_PER_HOUR;
    }

    public double getMonthlyFee() {
        return MONTHLY_FEE;
    }

    public int getFreeMinutes() {
        return FREE_MINUTES;
    }
}
