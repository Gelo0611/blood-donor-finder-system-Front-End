package com.example.blooddonorfinder.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MessagesResponse {

    private boolean success;

    private String message;

    @SerializedName("chat_closed")
    private boolean chatClosed;

    private List<MessageItem> messages;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public boolean isChatClosed() {
        return chatClosed;
    }

    public List<MessageItem> getMessages() {
        return messages;
    }
}