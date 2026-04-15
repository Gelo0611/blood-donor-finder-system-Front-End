package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.adapters.ChatListAdapter;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.ChatListResponse;
import com.example.blooddonorfinder.models.ConversationItem;
import com.example.blooddonorfinder.models.UnreadCountResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatListActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView txtUnreadCount, txtEmptyState;
    private RecyclerView recyclerChats;
    private ChatListAdapter adapter;
    private final List<ConversationItem> chatList = new ArrayList<>();
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        btnBack = findViewById(R.id.btnBack);
        txtUnreadCount = findViewById(R.id.txtUnreadCount);
        txtEmptyState = findViewById(R.id.txtEmptyState);
        recyclerChats = findViewById(R.id.recyclerChats);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        recyclerChats.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatListAdapter(this, chatList, currentUserId);
        recyclerChats.setAdapter(adapter);

        recyclerChats.addOnItemTouchListener(new RecyclerItemClickListener(recyclerChats,
                new RecyclerItemClickListener.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, int position) {
                        openSelectedChat(position);
                    }

                    @Override
                    public void onLongItemClick(View view, int position) {
                        openSelectedChat(position);
                    }
                }));

        btnBack.setOnClickListener(v -> finish());

        loadChats();
        loadUnreadCount();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadChats();
        loadUnreadCount();
    }

    private void loadChats() {
        RetrofitClient.getApiService().getChatList(currentUserId)
                .enqueue(new Callback<ChatListResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ChatListResponse> call, @NonNull Response<ChatListResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            chatList.clear();

                            if (response.body().getConversations() != null) {
                                chatList.addAll(response.body().getConversations());
                            }

                            adapter.notifyDataSetChanged();

                            if (chatList.isEmpty()) {
                                txtEmptyState.setVisibility(View.VISIBLE);
                                recyclerChats.setVisibility(View.GONE);
                            } else {
                                txtEmptyState.setVisibility(View.GONE);
                                recyclerChats.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Toast.makeText(ChatListActivity.this, "Failed to load chats", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ChatListResponse> call, @NonNull Throwable t) {
                        Toast.makeText(ChatListActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadUnreadCount() {
        RetrofitClient.getApiService().getUnreadChatCount(currentUserId)
                .enqueue(new Callback<UnreadCountResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<UnreadCountResponse> call, @NonNull Response<UnreadCountResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            txtUnreadCount.setText(String.valueOf(response.body().getUnread_count()));
                        } else {
                            txtUnreadCount.setText("0");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<UnreadCountResponse> call, @NonNull Throwable t) {
                        txtUnreadCount.setText("0");
                    }
                });
    }

    private void openSelectedChat(int position) {
        if (position < 0 || position >= chatList.size()) {
            return;
        }

        ConversationItem item = chatList.get(position);
        if (item == null) {
            Toast.makeText(this, "Chat not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        int conversationId = item.getId();
        if (conversationId <= 0) {
            Toast.makeText(this, "Invalid conversation.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(ChatListActivity.this, ChatActivity.class);
        intent.putExtra("conversation_id", conversationId);
        intent.putExtra("current_user_id", currentUserId);
        intent.putExtra("other_user_name", safeText(item.getOther_user_name(), "Chat"));
        intent.putExtra("other_user_role", safeText(item.getOther_user_role(), "User"));
        intent.putExtra("other_user_blood_type", safeText(item.getOther_user_blood_type(), ""));
        startActivity(intent);
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    public static class RecyclerItemClickListener implements RecyclerView.OnItemTouchListener {

        private final OnItemClickListener listener;
        private final GestureDetectorCompat gestureDetector;

        public interface OnItemClickListener {
            void onItemClick(View view, int position);
            void onLongItemClick(View view, int position);
        }

        public RecyclerItemClickListener(RecyclerView recyclerView, OnItemClickListener listener) {
            this.listener = listener;
            this.gestureDetector = new GestureDetectorCompat(recyclerView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onSingleTapUp(MotionEvent e) {
                            return true;
                        }

                        @Override
                        public void onLongPress(MotionEvent e) {
                            View child = recyclerView.findChildViewUnder(e.getX(), e.getY());
                            if (child != null && RecyclerItemClickListener.this.listener != null) {
                                RecyclerItemClickListener.this.listener.onLongItemClick(
                                        child,
                                        recyclerView.getChildAdapterPosition(child)
                                );
                            }
                        }
                    });
        }

        @Override
        public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
            View child = rv.findChildViewUnder(e.getX(), e.getY());
            if (child != null && listener != null && gestureDetector.onTouchEvent(e)) {
                listener.onItemClick(child, rv.getChildAdapterPosition(child));
                return true;
            }
            return false;
        }

        @Override
        public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
        }

        @Override
        public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        }
    }
}