package com.parking.scheduler;

import com.parking.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ParkingScheduler {
    @Autowired
    private ReservationService reservationService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void checkExpiredReservations() {
        reservationService.checkAndReleaseExpiredReservations();
    }
}
