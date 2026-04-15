package com.example.blooddonorfinder.models;

public class ConversationItem {
    private int id;
    private int blood_request_id;
    private int other_user_id;
    private String other_user_name;
    private String other_user_role;
    private String other_user_blood_type;
    private String other_user_profile_picture;
    private String request_blood_type;
    private String hospital_name;
    private String location;
    private String urgency_level;
    private String request_status;
    private String last_message;
    private String last_message_time;
    private int unread_count;
    private String updated_at;

    public int getId() { return id; }
    public int getBlood_request_id() { return blood_request_id; }
    public int getOther_user_id() { return other_user_id; }
    public String getOther_user_name() { return safe(other_user_name); }
    public String getOther_user_role() { return safe(other_user_role); }
    public String getOther_user_blood_type() { return safe(other_user_blood_type); }
    public String getOther_user_profile_picture() { return safe(other_user_profile_picture); }
    public String getRequest_blood_type() { return safe(request_blood_type); }
    public String getHospital_name() { return safe(hospital_name); }
    public String getLocation() { return safe(location); }
    public String getUrgency_level() { return safe(urgency_level); }
    public String getRequest_status() { return safe(request_status); }
    public String getLast_message() { return safe(last_message); }
    public String getLast_message_time() { return safe(last_message_time); }
    public int getUnread_count() { return unread_count; }
    public String getUpdated_at() { return safe(updated_at); }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}