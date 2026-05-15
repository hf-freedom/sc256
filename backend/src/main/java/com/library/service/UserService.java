package com.library.service;

import com.library.entity.Borrow;
import com.library.entity.User;
import com.library.enums.UserLevel;
import com.library.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private DataStorage dataStorage;

    @PostConstruct
    public void init() {
        User user1 = new User();
        user1.setId(dataStorage.userIdGenerator.getAndIncrement());
        user1.setUsername("user1");
        user1.setName("张三");
        user1.setLevel(UserLevel.NORMAL);
        dataStorage.userMap.put(user1.getId(), user1);

        User user2 = new User();
        user2.setId(dataStorage.userIdGenerator.getAndIncrement());
        user2.setUsername("user2");
        user2.setName("李四");
        user2.setLevel(UserLevel.SILVER);
        dataStorage.userMap.put(user2.getId(), user2);

        User user3 = new User();
        user3.setId(dataStorage.userIdGenerator.getAndIncrement());
        user3.setUsername("user3");
        user3.setName("王五");
        user3.setLevel(UserLevel.GOLD);
        dataStorage.userMap.put(user3.getId(), user3);
    }

    public List<User> getAllUsers() {
        return dataStorage.userMap.values().stream().collect(Collectors.toList());
    }

    public User getUserById(Long id) {
        return dataStorage.userMap.get(id);
    }

    public User createUser(User user) {
        user.setId(dataStorage.userIdGenerator.getAndIncrement());
        dataStorage.userMap.put(user.getId(), user);
        return user;
    }

    public void updateCreditScore(Long userId, int delta) {
        User user = dataStorage.userMap.get(userId);
        if (user != null) {
            int newScore = user.getCreditScore() + delta;
            user.setCreditScore(Math.max(0, Math.min(100, newScore)));
            
            if (user.getCreditScore() < 60) {
                user.setBorrowRestricted(true);
                user.setRestrictEndTime(LocalDateTime.now().plusDays(7));
            }
        }
    }

    public boolean canBorrow(User user) {
        if (user.isBorrowRestricted()) {
            if (user.getRestrictEndTime() != null && 
                user.getRestrictEndTime().isAfter(LocalDateTime.now())) {
                return false;
            } else {
                user.setBorrowRestricted(false);
                user.setRestrictEndTime(null);
            }
        }
        return user.getCreditScore() >= 60;
    }

    public int getCurrentBorrowCount(Long userId) {
        return (int) dataStorage.borrowMap.values().stream()
                .filter(b -> b.getUserId().equals(userId) && b.getReturnTime() == null)
                .count();
    }

    public boolean hasOverdueBooks(Long userId) {
        return dataStorage.borrowMap.values().stream()
                .filter(b -> b.getUserId().equals(userId) && b.getReturnTime() == null)
                .anyMatch(Borrow::isOverdue);
    }
}
