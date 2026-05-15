package com.library.enums;

public enum ReservationStatus {
    WAITING("等待中"),
    NOTIFIED("已通知待取书"),
    COMPLETED("已完成"),
    EXPIRED("已过期"),
    CANCELLED("已取消");

    private String description;

    ReservationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
