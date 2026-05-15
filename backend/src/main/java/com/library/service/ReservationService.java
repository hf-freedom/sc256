package com.library.service;

import com.library.entity.Book;
import com.library.entity.Reservation;
import com.library.entity.User;
import com.library.enums.ReservationStatus;
import com.library.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private DataStorage dataStorage;

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

    public Reservation createReservation(Long userId, Long bookId) {
        User user = userService.getUserById(userId);
        Book book = bookService.getBookById(bookId);

        if (user == null || book == null) {
            return null;
        }

        boolean hasExisting = dataStorage.reservationMap.values().stream()
                .anyMatch(r -> r.getUserId().equals(userId) &&
                        r.getBookId().equals(bookId) &&
                        (r.getStatus() == ReservationStatus.WAITING ||
                                r.getStatus() == ReservationStatus.NOTIFIED));
        if (hasExisting) {
            return null;
        }

        int queueSize = (int) dataStorage.reservationMap.values().stream()
                .filter(r -> r.getBookId().equals(bookId) &&
                        (r.getStatus() == ReservationStatus.WAITING ||
                                r.getStatus() == ReservationStatus.NOTIFIED))
                .count();

        Reservation reservation = new Reservation();
        reservation.setId(dataStorage.reservationIdGenerator.getAndIncrement());
        reservation.setUserId(userId);
        reservation.setBookId(bookId);
        reservation.setQueuePosition(queueSize + 1);

        dataStorage.reservationMap.put(reservation.getId(), reservation);
        return reservation;
    }

    public void notifyNextUser(Long bookId) {
        List<Reservation> waitingReservations = dataStorage.reservationMap.values().stream()
                .filter(r -> r.getBookId().equals(bookId) && r.getStatus() == ReservationStatus.WAITING)
                .sorted(Comparator.comparingInt(Reservation::getQueuePosition))
                .collect(Collectors.toList());

        if (!waitingReservations.isEmpty()) {
            Reservation first = waitingReservations.get(0);
            first.setStatus(ReservationStatus.NOTIFIED);
            first.setNotifyTime(LocalDateTime.now());
            first.setExpireTime(LocalDateTime.now().plusDays(2));

            User user = userService.getUserById(first.getUserId());
            Book book = bookService.getBookById(bookId);
            String notification = String.format("[通知] 用户%s您好，您预约的图书《%s》已可借阅，请在2天内前来取书",
                    user.getName(), book.getTitle());
            dataStorage.notifications.add(notification);
        }
    }

    public void processExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        dataStorage.reservationMap.values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.NOTIFIED)
                .forEach(r -> {
                    r.setStatus(ReservationStatus.EXPIRED);
                    r.setExpireTime(now);
                    updateQueuePositions(r.getBookId());
                    notifyNextUser(r.getBookId());

                    User user = userService.getUserById(r.getUserId());
                    Book book = bookService.getBookById(r.getBookId());
                    String notification = String.format("[通知] 用户%s预约的《%s》已过期，名额已顺延给下一位用户",
                            user.getName(), book.getTitle());
                    dataStorage.notifications.add(notification);
                });
    }

    private void updateQueuePositions(Long bookId) {
        List<Reservation> activeReservations = dataStorage.reservationMap.values().stream()
                .filter(r -> r.getBookId().equals(bookId) &&
                        (r.getStatus() == ReservationStatus.WAITING ||
                                r.getStatus() == ReservationStatus.NOTIFIED))
                .sorted(Comparator.comparing(Reservation::getReserveTime))
                .collect(Collectors.toList());

        for (int i = 0; i < activeReservations.size(); i++) {
            activeReservations.get(i).setQueuePosition(i + 1);
        }
    }

    public List<Reservation> getReservationsByBook(Long bookId) {
        return dataStorage.reservationMap.values().stream()
                .filter(r -> r.getBookId().equals(bookId))
                .collect(Collectors.toList());
    }

    public List<Reservation> getReservationsByUser(Long userId) {
        return dataStorage.reservationMap.values().stream()
                .filter(r -> r.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Reservation> getAllReservations() {
        return dataStorage.reservationMap.values().stream().collect(Collectors.toList());
    }

    public void completeReservation(Long reservationId) {
        Reservation reservation = dataStorage.reservationMap.get(reservationId);
        if (reservation != null) {
            reservation.setStatus(ReservationStatus.COMPLETED);
            updateQueuePositions(reservation.getBookId());
        }
    }

    public List<String> getNotifications() {
        return dataStorage.notifications;
    }
}
