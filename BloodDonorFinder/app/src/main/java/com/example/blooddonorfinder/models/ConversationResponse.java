package com.example.blooddonorfinder.models;

public class ConversationResponse {
    private boolean success;
    private String message;
    private Conversation conversation;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Conversation getConversation() { return conversation; }

    public static class Conversation {
        private int id;
        private int blood_request_id;
        private int requester_id;
        private int donor_id;
        private int other_user_id;
        private String other_user_name;
        private String other_user_role;
        private String other_user_blood_type;
        private String created_at;
        private String updated_at;

        public int getId() { return id; }
        public int getBlood_request_id() { return blood_request_id; }
        public int getRequester_id() { return requester_id; }
        public int getDonor_id() { return donor_id; }
        public int getOther_user_id() { return other_user_id; }
        public String getOther_user_name() { return other_user_name == null ? "" : other_user_name; }
        public String getOther_user_role() { return other_user_role == null ? "" : other_user_role; }
        public String getOther_user_blood_type() { return other_user_blood_type == null ? "" : other_user_blood_type; }
        public String getCreated_at() { return created_at == null ? "" : created_at; }
        public String getUpdated_at() { return updated_at == null ? "" : updated_at; }
    }
}