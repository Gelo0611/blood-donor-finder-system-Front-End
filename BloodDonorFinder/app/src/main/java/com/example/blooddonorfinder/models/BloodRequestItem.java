package com.example.blooddonorfinder.models;

public class BloodRequestItem {
    private int id;
    private int requester_id;
    private Integer donor_id;
    private String blood_type;
    private String hospital_name;
    private String location;
    private String contact_number;
    private String urgency_level;
    private String notes;
    private String status;
    private String created_at;
    private String updated_at;

    public int getId() {
        return id;
    }

    public int getRequester_id() {
        return requester_id;
    }

    public Integer getDonor_id() {
        return donor_id;
    }

    public String getBlood_type() {
        return safe(blood_type);
    }

    public String getHospital_name() {
        return safe(hospital_name);
    }

    public String getLocation() {
        return safe(location);
    }

    public String getContact_number() {
        return safe(contact_number);
    }

    public String getUrgency_level() {
        return safe(urgency_level);
    }

    public String getNotes() {
        return safe(notes);
    }

    public String getStatus() {
        return safe(status);
    }

    public String getCreated_at() {
        return safe(created_at);
    }

    public String getUpdated_at() {
        return safe(updated_at);
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}