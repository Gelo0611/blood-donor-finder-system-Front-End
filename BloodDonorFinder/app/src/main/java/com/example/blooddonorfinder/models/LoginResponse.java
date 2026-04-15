package com.example.blooddonorfinder.models;

public class LoginResponse {
    private String message;
    private User user;
    private String account_status;

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    public String getAccount_status() {
        return account_status;
    }
}