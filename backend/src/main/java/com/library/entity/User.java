package com.library.entity;

import com.library.enums.UserLevel;

import java.time.LocalDateTime;

public class User {
    private Long id;
    private String username;
    private String name;
    private UserLevel level;
    private int creditScore;
    private boolean borrowRestricted;
    private LocalDateTime restrictEndTime;
    private LocalDateTime createTime;

    public User() {
        this.creditScore = 100;
        this.borrowRestricted = false;
        this.createTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public UserLevel getLevel() { return level; }
    public void setLevel(UserLevel level) { this.level = level; }
    public int getCreditScore() { return creditScore; }
    public void setCreditScore(int creditScore) { this.creditScore = creditScore; }
    public boolean isBorrowRestricted() { return borrowRestricted; }
    public void setBorrowRestricted(boolean borrowRestricted) { this.borrowRestricted = borrowRestricted; }
    public LocalDateTime getRestrictEndTime() { return restrictEndTime; }
    public void setRestrictEndTime(LocalDateTime restrictEndTime) { this.restrictEndTime = restrictEndTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
