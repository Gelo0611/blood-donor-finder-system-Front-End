package com.example.blooddonorfinder.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.activities.ChatActivity;
import com.example.blooddonorfinder.models.ConversationItem;

import java.util.List;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ViewHolder> {

    private final Context context;
    private final List<ConversationItem> list;
    private final int currentUserId;

    public ChatListAdapter(Context context, List<ConversationItem> list, int currentUserId) {
        this.context = context;
        this.list = list;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public ChatListAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_conversation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatListAdapter.ViewHolder holder, int position) {
        ConversationItem item = list.get(position);

        holder.txtOtherUserName.setText(item.getOther_user_name().isEmpty() ? "User" : item.getOther_user_name());

        String roleBlood = capitalize(item.getOther_user_role());
        if (!item.getOther_user_blood_type().isEmpty()) {
            roleBlood += " • " + item.getOther_user_blood_type();
        }
        holder.txtRoleBlood.setText(roleBlood);

        holder.txtLastMessage.setText(item.getLast_message().isEmpty() ? "No messages yet" : item.getLast_message());
        holder.txtLastTime.setText(formatTime(item.getLast_message_time()));

        if (item.getUnread_count() > 0) {
            holder.txtUnreadBadge.setVisibility(View.VISIBLE);
            holder.txtUnreadBadge.setText(String.valueOf(item.getUnread_count()));
        } else {
            holder.txtUnreadBadge.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra("conversation_id", item.getId());
            intent.putExtra("current_user_id", currentUserId);
            intent.putExtra("other_user_name", item.getOther_user_name());
            intent.putExtra("other_user_role", item.getOther_user_role());
            intent.putExtra("other_user_blood_type", item.getOther_user_blood_type());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtOtherUserName, txtLastTime, txtRoleBlood, txtLastMessage, txtUnreadBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtOtherUserName = itemView.findViewById(R.id.txtOtherUserName);
            txtLastTime = itemView.findViewById(R.id.txtLastTime);
            txtRoleBlood = itemView.findViewById(R.id.txtRoleBlood);
            txtLastMessage = itemView.findViewById(R.id.txtLastMessage);
            txtUnreadBadge = itemView.findViewById(R.id.txtUnreadBadge);
        }
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "User";
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private String formatTime(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        try {
            String[] parts = raw.split(" ");
            if (parts.length >= 2) {
                String[] hm = parts[1].split(":");
                int hour = Integer.parseInt(hm[0]);
                String minute = hm[1];
                String ampm = hour >= 12 ? "PM" : "AM";
                hour = hour % 12;
                if (hour == 0) hour = 12;
                return hour + ":" + minute + " " + ampm;
            }
        } catch (Exception ignored) {}
        return raw;
    }
}