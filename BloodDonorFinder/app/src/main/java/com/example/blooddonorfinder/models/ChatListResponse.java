package com.example.blooddonorfinder.models;

import java.util.List;

public class ChatListResponse {
    private boolean success;
    private List<ConversationItem> conversations;

    public boolean isSuccess() { return success; }
    public List<ConversationItem> getConversations() { return conversations; }
}