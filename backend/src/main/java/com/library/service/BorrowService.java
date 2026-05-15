package com.library.service;

import com.library.dto.BorrowResult;
import com.library.entity.Book;
import com.library.entity.Borrow;
import com.library.entity.Reservation;
import com.library.entity.User;
import com.library.enums.ReservationStatus;
import com.library.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BorrowService {

    @Autowired
    private DataStorage dataStorage;

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

    @Autowired
    private ReservationService reservationService;

    public BorrowResult borrowBook(Long userId, Long bookId) {
        User user = userService.getUserById(userId);
        Book book = bookService.getBookById(bookId);

        if (user == null || book == null) {
            return new BorrowResult(false, "用户或图书不存在");
        }

        if (user.getCreditScore() < 60) {
            return new BorrowResult(false, "信用分低于60分，禁止借阅");
        }

        if (user.isBorrowRestricted()) {
            return new BorrowResult(false, "用户当前处于借阅限制状态");
        }

        if (userService.hasOverdueBooks(userId)) {
            return new BorrowResult(false, "用户有逾期未还图书，请先归还");
        }

        int currentBorrowCount = userService.getCurrentBorrowCount(userId);
        int maxBorrowCount = user.getLevel().getMaxBorrowCount();
        if (currentBorrowCount >= maxBorrowCount) {
            return new BorrowResult(false, String.format("已达到借阅上限，当前借阅%d本，最多可借%d本",
                    currentBorrowCount, maxBorrowCount));
        }

        Reservation notifiedReservation = dataStorage.reservationMap.values().stream()
                .filter(r -> r.getUserId().equals(userId) &&
                        r.getBookId().equals(bookId) &&
                        r.getStatus() == ReservationStatus.NOTIFIED)
                .findFirst()
                .orElse(null);

        if (book.getAvailableStock() <= 0 && notifiedReservation == null) {
            Reservation reservation = reservationService.createReservation(userId, bookId);
            if (reservation != null) {
                return new BorrowResult(false, String.format("图书库存不足，已加入预约队列，当前排位第%d",
                        reservation.getQueuePosition()));
            }
            return new BorrowResult(false, "图书库存不足，预约失败");
        }

        if (notifiedReservation != null) {
            reservationService.completeReservation(notifiedReservation.getId());
            String notification = String.format("[通知] 用户%s已完成《%s》的预约取书",
                    user.getName(), book.getTitle());
            dataStorage.notifications.add(notification);
        } else {
            if (!bookService.decreaseStock(bookId)) {
                return new BorrowResult(false, "图书库存不足");
            }
        }

        Borrow borrow = new Borrow();
        borrow.setId(dataStorage.borrowIdGenerator.getAndIncrement());
        borrow.setUserId(userId);
        borrow.setBookId(bookId);
        borrow.setBorrowTime(LocalDateTime.now());
        borrow.setDueTime(LocalDateTime.now().plusDays(user.getLevel().getMaxBorrowDays()));

        dataStorage.borrowMap.put(borrow.getId(), borrow);
        return new BorrowResult(true, "借阅成功", borrow);
    }

    public Borrow returnBook(Long borrowId) {
        Borrow borrow = dataStorage.borrowMap.get(borrowId);
        if (borrow == null || borrow.getReturnTime() != null) {
            return null;
        }

        borrow.setReturnTime(LocalDateTime.now());

        if (borrow.getReturnTime().isAfter(borrow.getDueTime())) {
            int overdueDays = (int) ChronoUnit.DAYS.between(borrow.getDueTime(), borrow.getReturnTime());
            borrow.setOverdue(true);
            borrow.setOverdueDays(overdueDays);

            int penalty = Math.min(overdueDays * 2, 20);
            userService.updateCreditScore(borrow.getUserId(), -penalty);
        }

        bookService.increaseStock(borrow.getBookId());
        
        reservationService.notifyNextUser(borrow.getBookId());

        return borrow;
    }

    public Borrow renewBook(Long borrowId) {
        Borrow borrow = dataStorage.borrowMap.get(borrowId);
        if (borrow == null || borrow.getReturnTime() != null) {
            return null;
        }

        Book book = bookService.getBookById(borrow.getBookId());
        User user = userService.getUserById(borrow.getUserId());

        if (borrow.getRenewTimes() >= book.getType().getMaxRenewTimes()) {
            return null;
        }

        if (borrow.isOverdue()) {
            return null;
        }

        long waitingCount = dataStorage.reservationMap.values().stream()
                .filter(r -> r.getBookId().equals(borrow.getBookId()) &&
                        (r.getStatus() == ReservationStatus.WAITING ||
                                r.getStatus() == ReservationStatus.NOTIFIED))
                .count();
        if (waitingCount > 0) {
            return null;
        }

        int renewDays = user.getLevel().getMaxBorrowDays();
        borrow.setDueTime(borrow.getDueTime().plusDays(renewDays));
        borrow.setRenewTimes(borrow.getRenewTimes() + 1);

        return borrow;
    }

    public void processOverdueBooks() {
        LocalDateTime now = LocalDateTime.now();
        dataStorage.borrowMap.values().stream()
                .filter(b -> b.getReturnTime() == null && !b.isOverdue())
                .forEach(b -> {
                    b.setOverdue(true);
                    b.setOverdueDays(5);
                    int penalty = Math.min(5 * 2, 20);
                    userService.updateCreditScore(b.getUserId(), -penalty);
                });
    }

    public void recoverCreditScore() {
        dataStorage.userMap.values().forEach(user -> {
            if (user.getCreditScore() < 100 && user.getCreditScore() >= 60) {
                user.setCreditScore(Math.min(100, user.getCreditScore() + 1));
            }
        });
    }

    public List<Borrow> getBorrowsByUser(Long userId) {
        return dataStorage.borrowMap.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Borrow> getBorrowsByBook(Long bookId) {
        return dataStorage.borrowMap.values().stream()
                .filter(b -> b.getBookId().equals(bookId))
                .collect(Collectors.toList());
    }

    public List<Borrow> getAllBorrows() {
        return dataStorage.borrowMap.values().stream().collect(Collectors.toList());
    }
}
