package com.library.enums;

public enum BookType {
    NORMAL("普通图书", 2),
    HOT("热门图书", 0);

    private String description;
    private int maxRenewTimes;

    BookType(String description, int maxRenewTimes) {
        this.description = description;
        this.maxRenewTimes = maxRenewTimes;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxRenewTimes() {
        return maxRenewTimes;
    }
}
