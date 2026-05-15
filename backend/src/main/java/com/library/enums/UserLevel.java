package com.library.enums;

public enum UserLevel {
    NORMAL("普通用户", 3, 30),
    SILVER("银卡用户", 5, 45),
    GOLD("金卡用户", 10, 60);

    private String description;
    private int maxBorrowCount;
    private int maxBorrowDays;

    UserLevel(String description, int maxBorrowCount, int maxBorrowDays) {
        this.description = description;
        this.maxBorrowCount = maxBorrowCount;
        this.maxBorrowDays = maxBorrowDays;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxBorrowCount() {
        return maxBorrowCount;
    }

    public int getMaxBorrowDays() {
        return maxBorrowDays;
    }
}
