package com.example.blooddonorfinder.api;

import com.example.blooddonorfinder.models.BloodRequestItem;
import com.example.blooddonorfinder.models.ChatListResponse;
import com.example.blooddonorfinder.models.ConversationResponse;
import com.example.blooddonorfinder.models.GenericResponse;
import com.example.blooddonorfinder.models.LoginResponse;
import com.example.blooddonorfinder.models.MessagesResponse;
import com.example.blooddonorfinder.models.NotificationItem;
import com.example.blooddonorfinder.models.RegisterResponse;
import com.example.blooddonorfinder.models.SendMessageResponse;
import com.example.blooddonorfinder.models.UnreadCountResponse;
import com.example.blooddonorfinder.models.User;
import com.example.blooddonorfinder.models.RedeemRewardResponse;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ================= LOGIN =================
    @FormUrlEncoded
    @POST("login")
    Call<LoginResponse> login(
            @Field("email") String email,
            @Field("password") String password
    );

    // ================= REGISTER (UPDATED NA) =================
    @Multipart
    @POST("register")
    Call<RegisterResponse> register(
            @Part("first_name") RequestBody firstName,
            @Part("middle_name") RequestBody middleName,
            @Part("last_name") RequestBody lastName,
            @Part("suffix") RequestBody suffix,
            @Part("age") RequestBody age,
            @Part("email") RequestBody email,
            @Part("password") RequestBody password,
            @Part("role") RequestBody role,
            @Part("blood_type") RequestBody bloodType,
            @Part("phone") RequestBody phone,
            @Part("location") RequestBody location,
            @Part MultipartBody.Part idImage,
            @Part MultipartBody.Part selfieImage,
            @Part MultipartBody.Part bloodTypeTestResult
    );

    // ================= REWARD SYSTEM =================
    @FormUrlEncoded
    @POST("redeem-reward")
    Call<RedeemRewardResponse> redeemReward(
            @Field("user_id") int userId
    );

    // ================= DONOR SEARCH =================
    @GET("donors/search")
    Call<List<User>> searchDonors(
            @Query("blood_type") String bloodType,
            @Query("location") String location
    );

    // ================= NOTIFICATIONS =================
    @GET("notifications/{userId}")
    Call<List<NotificationItem>> getNotifications(
            @Path("userId") int userId
    );

    @POST("notifications/{id}/read")
    Call<GenericResponse> markNotificationAsRead(
            @Path("id") int notificationId
    );

    @POST("notifications/mark-all-read/{userId}")
    Call<GenericResponse> markAllNotificationsAsRead(@Path("userId") int userId);

    // ================= DONOR AVAILABILITY =================
    @FormUrlEncoded
    @POST("donor/update-availability/{id}")
    Call<GenericResponse> updateAvailability(
            @Path("id") int userId,
            @Field("availability") int availability
    );

    // ================= BLOOD REQUEST =================
    @GET("blood-requests")
    Call<List<BloodRequestItem>> getBloodRequests();

    @GET("blood-requests/{id}")
    Call<BloodRequestItem> getBloodRequestDetails(
            @Path("id") int requestId
    );

    @FormUrlEncoded
    @POST("blood-requests")
    Call<GenericResponse> createBloodRequest(
            @Field("requester_id") int requesterId,
            @Field("blood_type") String bloodType,
            @Field("hospital_name") String hospitalName,
            @Field("location") String location,
            @Field("contact_number") String contactNumber,
            @Field("urgency_level") String urgencyLevel,
            @Field("notes") String notes
    );

    @FormUrlEncoded
    @POST("update-blood-request")
    Call<GenericResponse> updateBloodRequest(
            @Field("request_id") int requestId,
            @Field("blood_type") String bloodType,
            @Field("hospital_name") String hospitalName,
            @Field("location") String location,
            @Field("contact_number") String contactNumber,
            @Field("urgency_level") String urgencyLevel,
            @Field("notes") String notes
    );

    @FormUrlEncoded
    @POST("delete-blood-request")
    Call<GenericResponse> deleteBloodRequest(
            @Field("request_id") int requestId
    );

    @FormUrlEncoded
    @POST("accept-blood-request")
    Call<GenericResponse> acceptBloodRequest(
            @Field("request_id") int requestId,
            @Field("donor_id") int donorId
    );

    @FormUrlEncoded
    @POST("mark-completed")
    Call<GenericResponse> markCompleted(
            @Field("request_id") int requestId
    );

    // ================= PASSWORD =================
    @FormUrlEncoded
    @POST("change-password")
    Call<GenericResponse> changePassword(
            @Field("user_id") int userId,
            @Field("current_password") String currentPassword,
            @Field("new_password") String newPassword,
            @Field("confirm_password") String confirmPassword
    );

    @FormUrlEncoded
    @POST("forgot-password")
    Call<GenericResponse> forgotPassword(
            @Field("email") String email,
            @Field("new_password") String newPassword,
            @Field("confirm_password") String confirmPassword
    );

    @FormUrlEncoded
    @POST("update-phone-number")
    Call<GenericResponse> updatePhoneNumber(
            @Field("user_id") int userId,
            @Field("phone") String phone
    );

    // ================= OTP =================
    @FormUrlEncoded
    @POST("send-register-otp")
    Call<GenericResponse> sendRegisterOtp(
            @Field("email") String email
    );

    @FormUrlEncoded
    @POST("verify-register-otp")
    Call<GenericResponse> verifyRegisterOtp(
            @Field("email") String email,
            @Field("otp_code") String otpCode
    );

    @FormUrlEncoded
    @POST("send-forgot-password-otp")
    Call<GenericResponse> sendForgotPasswordOtp(
            @Field("email") String email
    );

    @FormUrlEncoded
    @POST("verify-forgot-password-otp")
    Call<GenericResponse> verifyForgotPasswordOtp(
            @Field("email") String email,
            @Field("otp_code") String otpCode,
            @Field("new_password") String newPassword,
            @Field("confirm_password") String confirmPassword
    );

    @FormUrlEncoded
    @POST("send-change-password-otp")
    Call<GenericResponse> sendChangePasswordOtp(
            @Field("user_id") int userId,
            @Field("email") String email,
            @Field("current_password") String currentPassword
    );

    @FormUrlEncoded
    @POST("verify-change-password-otp")
    Call<GenericResponse> verifyChangePasswordOtp(
            @Field("user_id") int userId,
            @Field("email") String email,
            @Field("current_password") String currentPassword,
            @Field("otp_code") String otpCode,
            @Field("new_password") String newPassword,
            @Field("confirm_password") String confirmPassword
    );

    // ================= PROFILE =================
    @Multipart
    @POST("upload-profile-picture")
    Call<GenericResponse> uploadProfilePicture(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image
    );

    @GET("user-profile/{id}")
    Call<LoginResponse> getUserProfile(
            @Path("id") int userId
    );

    // ================= CHAT =================
    @FormUrlEncoded
    @POST("chat/conversation")
    Call<ConversationResponse> getOrCreateConversation(
            @Field("blood_request_id") int bloodRequestId,
            @Field("user_id") int userId
    );

    @GET("chat/conversations")
    Call<ChatListResponse> getChatList(
            @Query("user_id") int userId
    );

    @GET("chat/conversations/{conversationId}/messages")
    Call<MessagesResponse> getMessages(
            @Path("conversationId") int conversationId,
            @Query("user_id") int userId
    );

    @FormUrlEncoded
    @POST("chat/conversations/{conversationId}/messages")
    Call<SendMessageResponse> sendMessage(
            @Path("conversationId") int conversationId,
            @Field("sender_id") int senderId,
            @Field("message") String message
    );

    @GET("chat/unread-count")
    Call<UnreadCountResponse> getUnreadChatCount(
            @Query("user_id") int userId
    );

    @FormUrlEncoded
    @POST("chat/conversations/{conversationId}/mark-read")
    Call<GenericResponse> markConversationAsRead(
            @Path("conversationId") int conversationId,
            @Field("user_id") int userId
    );
}