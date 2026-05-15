package com.library.dto;

import com.library.entity.Borrow;

public class BorrowResult {
    private boolean success;
    private String message;
    private Borrow borrow;

    public BorrowResult(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.borrow = null;
    }

    public BorrowResult(boolean success, String message, Borrow borrow) {
        this.success = success;
        this.message = message;
        this.borrow = borrow;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Borrow getBorrow() {
        return borrow;
    }

    public void setBorrow(Borrow borrow) {
        this.borrow = borrow;
    }
}
