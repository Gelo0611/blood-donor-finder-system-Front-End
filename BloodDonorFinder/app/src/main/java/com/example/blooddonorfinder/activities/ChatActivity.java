package com.example.blooddonorfinder.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.adapters.ChatMessageAdapter;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;
import com.example.blooddonorfinder.models.MessageItem;
import com.example.blooddonorfinder.models.MessagesResponse;
import com.example.blooddonorfinder.models.SendMessageResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView txtChatName, txtChatSubtitle, txtChatClosed;
    private RecyclerView recyclerMessages;
    private EditText etMessage;
    private Button btnSend;

    private final List<MessageItem> messageList = new ArrayList<>();
    private ChatMessageAdapter adapter;

    private int conversationId;
    private int currentUserId;
    private String otherUserName;
    private String otherUserRole;
    private String otherUserBloodType;

    private boolean isChatClosed = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable refreshRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        btnBack = findViewById(R.id.btnBack);
        txtChatName = findViewById(R.id.txtChatName);
        txtChatSubtitle = findViewById(R.id.txtChatSubtitle);
        txtChatClosed = findViewById(R.id.txtChatClosed);
        recyclerMessages = findViewById(R.id.recyclerMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        conversationId = getIntent().getIntExtra("conversation_id", -1);
        currentUserId = getIntent().getIntExtra("current_user_id", -1);
        otherUserName = getIntent().getStringExtra("other_user_name");
        otherUserRole = getIntent().getStringExtra("other_user_role");
        otherUserBloodType = getIntent().getStringExtra("other_user_blood_type");

        txtChatName.setText((otherUserName == null || otherUserName.trim().isEmpty()) ? "Chat" : otherUserName);

        String subtitle = capitalize(otherUserRole);
        if (otherUserBloodType != null && !otherUserBloodType.trim().isEmpty()) {
            if (!TextUtils.isEmpty(subtitle)) {
                subtitle += " • " + otherUserBloodType;
            } else {
                subtitle = otherUserBloodType;
            }
        }
        txtChatSubtitle.setText(TextUtils.isEmpty(subtitle) ? "User" : subtitle);

        btnBack.setOnClickListener(v -> finish());

        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatMessageAdapter(this, messageList, currentUserId);
        recyclerMessages.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendMessage());

        unlockChatUI();
        loadMessages(true);
        markAsRead();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                loadMessages(false);
                markAsRead();
                handler.postDelayed(this, 3000);
            }
        };
        handler.post(refreshRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (refreshRunnable != null) {
            handler.removeCallbacks(refreshRunnable);
        }
    }

    private void loadMessages(boolean scrollBottom) {
        RetrofitClient.getApiService().getMessages(conversationId, currentUserId)
                .enqueue(new Callback<MessagesResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<MessagesResponse> call, @NonNull Response<MessagesResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            MessagesResponse body = response.body();

                            if (body.isSuccess()) {
                                messageList.clear();
                                if (body.getMessages() != null) {
                                    messageList.addAll(body.getMessages());
                                }
                                adapter.notifyDataSetChanged();

                                if (!messageList.isEmpty() && scrollBottom) {
                                    recyclerMessages.scrollToPosition(messageList.size() - 1);
                                }

                                if (body.isChatClosed()) {
                                    lockChatUI("This request is already completed. You can no longer send messages.");
                                } else {
                                    unlockChatUI();
                                }

                            } else {
                                if (containsClosedMessage(body.getMessage())) {
                                    lockChatUI("This request is already completed. You can no longer send messages.");
                                } else {
                                    Toast.makeText(ChatActivity.this,
                                            safeMessage(body.getMessage(), "Failed to load chat."),
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else if (response.code() == 403) {
                            lockChatUI("This request is already completed. You can no longer send messages.");
                        } else {
                            Toast.makeText(ChatActivity.this,
                                    "Failed to load chat.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<MessagesResponse> call, @NonNull Throwable t) {
                        Toast.makeText(ChatActivity.this, "Error loading chat.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendMessage() {
        if (isChatClosed) {
            Toast.makeText(this,
                    "This request is already completed. You can no longer send messages.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String text = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(text)) {
            return;
        }

        RetrofitClient.getApiService().sendMessage(conversationId, currentUserId, text)
                .enqueue(new Callback<SendMessageResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<SendMessageResponse> call, @NonNull Response<SendMessageResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            SendMessageResponse body = response.body();

                            if (body.isSuccess()) {
                                etMessage.setText("");
                                loadMessages(true);
                            } else {
                                if (containsClosedMessage(body.getMessage())) {
                                    lockChatUI("This request is already completed. You can no longer send messages.");
                                } else {
                                    Toast.makeText(ChatActivity.this,
                                            safeMessage(body.getMessage(), "Failed to send message."),
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else if (response.code() == 403) {
                            lockChatUI("This request is already completed. You can no longer send messages.");
                        } else {
                            Toast.makeText(ChatActivity.this,
                                    "Failed to send message.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<SendMessageResponse> call, @NonNull Throwable t) {
                        Toast.makeText(ChatActivity.this, "Error sending message.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void markAsRead() {
        RetrofitClient.getApiService().markConversationAsRead(conversationId, currentUserId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GenericResponse> call, @NonNull Response<GenericResponse> response) {
                        // no-op
                    }

                    @Override
                    public void onFailure(@NonNull Call<GenericResponse> call, @NonNull Throwable t) {
                        // no-op
                    }
                });
    }

    private void lockChatUI(String message) {
        isChatClosed = true;
        txtChatClosed.setVisibility(View.VISIBLE);
        txtChatClosed.setText(message);

        etMessage.setEnabled(false);
        etMessage.setFocusable(false);
        etMessage.setFocusableInTouchMode(false);
        etMessage.setClickable(false);
        etMessage.setText("");
        etMessage.setHint("Chat is closed");

        btnSend.setEnabled(false);
        btnSend.setAlpha(0.5f);
    }

    private void unlockChatUI() {
        isChatClosed = false;
        txtChatClosed.setVisibility(View.GONE);

        etMessage.setEnabled(true);
        etMessage.setFocusable(true);
        etMessage.setFocusableInTouchMode(true);
        etMessage.setClickable(true);
        etMessage.setHint("Type a message");

        btnSend.setEnabled(true);
        btnSend.setAlpha(1f);
    }

    private boolean containsClosedMessage(String message) {
        if (message == null) return false;
        String lower = message.toLowerCase();
        return lower.contains("already completed") || lower.contains("chat is closed");
    }

    private String safeMessage(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private String capitalize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        String clean = text.trim().toLowerCase();
        return Character.toUpperCase(clean.charAt(0)) + clean.substring(1);
    }
}