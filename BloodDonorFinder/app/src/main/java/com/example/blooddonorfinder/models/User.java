package com.example.blooddonorfinder.models;

import com.google.gson.annotations.SerializedName;

public class User {

    private int id;
    private String name;
    private String email;
    private String role;

    @SerializedName("blood_type")
    private String blood_type;

    private String phone;
    private String location;

    @SerializedName("account_status")
    private String account_status;

    private boolean availability;

    @SerializedName("profile_picture")
    private String profile_picture;

    @SerializedName("donor_points")
    private int donor_points;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getBlood_type() {
        return blood_type;
    }

    public String getPhone() {
        return phone;
    }

    public String getLocation() {
        return location;
    }

    public String getAccount_status() {
        return account_status;
    }

    public boolean isAvailability() {
        return availability;
    }

    public String getProfile_picture() {
        return profile_picture;
    }

    public int getDonor_points() {
        return donor_points;
    }
}