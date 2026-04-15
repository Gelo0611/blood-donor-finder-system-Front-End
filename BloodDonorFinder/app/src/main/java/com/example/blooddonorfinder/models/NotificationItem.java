package com.example.blooddonorfinder.models;

public class NotificationItem {
    private int id;
    private int user_id;
    private String title;
    private String message;
    private int is_read;
    private String type;
    private int reference_id;
    private String created_at;
    private String updated_at;

    private int message_count;
    private String other_user_name;
    private String other_user_role;
    private String other_user_blood_type;

    public int getId() {
        return id;
    }

    public int getUser_id() {
        return user_id;
    }

    public String getTitle() {
        return title == null ? "" : title;
    }

    public String getMessage() {
        return message == null ? "" : message;
    }

    public int getIs_read() {
        return is_read;
    }

    public void setIs_read(int is_read) {
        this.is_read = is_read;
    }

    public String getType() {
        return type == null ? "" : type;
    }

    public int getReferenceId() {
        return reference_id;
    }

    public String getCreated_at() {
        return created_at == null ? "" : created_at;
    }

    public String getUpdated_at() {
        return updated_at == null ? "" : updated_at;
    }

    public int getMessageCount() {
        return message_count;
    }

    public String getOtherUserName() {
        return other_user_name == null ? "" : other_user_name;
    }

    public String getOtherUserRole() {
        return other_user_role == null ? "" : other_user_role;
    }

    public String getOtherUserBloodType() {
        return other_user_blood_type == null ? "" : other_user_blood_type;
    }
}