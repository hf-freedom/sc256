package com.library.controller;

import com.library.common.Result;
import com.library.entity.Reservation;
import com.library.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping
    public Result<List<Reservation>> getAllReservations() {
        return Result.success(reservationService.getAllReservations());
    }

    @GetMapping("/user/{userId}")
    public Result<List<Reservation>> getReservationsByUser(@PathVariable Long userId) {
        return Result.success(reservationService.getReservationsByUser(userId));
    }

    @GetMapping("/book/{bookId}")
    public Result<List<Reservation>> getReservationsByBook(@PathVariable Long bookId) {
        return Result.success(reservationService.getReservationsByBook(bookId));
    }

    @PostMapping
    public Result<Reservation> createReservation(@RequestParam Long userId, @RequestParam Long bookId) {
        Reservation reservation = reservationService.createReservation(userId, bookId);
        if (reservation == null) {
            return Result.error("预约失败");
        }
        return Result.success(reservation);
    }

    @GetMapping("/notifications")
    public Result<List<String>> getNotifications() {
        return Result.success(reservationService.getNotifications());
    }

    @PostMapping("/process-expired")
    public Result<String> processExpiredReservations() {
        reservationService.processExpiredReservations();
        return Result.success("预约过期处理完成");
    }
}
