package com.library.task;

import com.library.service.BorrowService;
import com.library.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private ReservationService reservationService;

    @Scheduled(cron = "0 0 1 * * ?")
    public void processDailyTasks() {
        borrowService.processOverdueBooks();
        reservationService.processExpiredReservations();
        borrowService.recoverCreditScore();
    }
}
