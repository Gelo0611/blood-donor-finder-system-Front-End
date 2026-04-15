package com.example.blooddonorfinder.models;

public class SendMessageResponse {
    private boolean success;
    private String message;
    private MessageItem message_data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public MessageItem getMessage_data() { return message_data; }
}