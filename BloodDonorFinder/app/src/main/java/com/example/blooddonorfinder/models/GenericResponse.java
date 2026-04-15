package com.example.blooddonorfinder.models;

import com.google.gson.annotations.SerializedName;

public class GenericResponse {

    private boolean success;
    private String message;

    @SerializedName("profile_picture")
    private String profilePicture;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getProfilePicture() {
        return profilePicture;
    }
}