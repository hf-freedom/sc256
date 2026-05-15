package com.library.storage;

import com.library.entity.Book;
import com.library.entity.Borrow;
import com.library.entity.Reservation;
import com.library.entity.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DataStorage {
    public final Map<Long, User> userMap = new ConcurrentHashMap<>();
    public final Map<Long, Book> bookMap = new ConcurrentHashMap<>();
    public final Map<Long, Borrow> borrowMap = new ConcurrentHashMap<>();
    public final Map<Long, Reservation> reservationMap = new ConcurrentHashMap<>();

    public final AtomicLong userIdGenerator = new AtomicLong(1);
    public final AtomicLong bookIdGenerator = new AtomicLong(1);
    public final AtomicLong borrowIdGenerator = new AtomicLong(1);
    public final AtomicLong reservationIdGenerator = new AtomicLong(1);

    public final List<String> notifications = new ArrayList<>();
}
