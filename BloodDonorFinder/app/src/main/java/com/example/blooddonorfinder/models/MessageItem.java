package com.example.blooddonorfinder.models;

public class MessageItem {
    private int id;
    private int conversation_id;
    private int sender_id;
    private int receiver_id;
    private String message;
    private boolean is_read;
    private String created_at;

    public int getId() { return id; }
    public int getConversation_id() { return conversation_id; }
    public int getSender_id() { return sender_id; }
    public int getReceiver_id() { return receiver_id; }
    public String getMessage() { return message == null ? "" : message; }
    public boolean isIs_read() { return is_read; }
    public String getCreated_at() { return created_at == null ? "" : created_at; }
}