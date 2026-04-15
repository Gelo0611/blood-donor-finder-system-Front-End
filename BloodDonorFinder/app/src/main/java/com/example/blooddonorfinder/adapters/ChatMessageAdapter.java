package com.example.blooddonorfinder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.models.MessageItem;

import java.util.List;

public class ChatMessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SENT = 1;
    private static final int TYPE_RECEIVED = 2;

    private final Context context;
    private final List<MessageItem> messages;
    private final int currentUserId;

    public ChatMessageAdapter(Context context, List<MessageItem> messages, int currentUserId) {
        this.context = context;
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getSender_id() == currentUserId ? TYPE_SENT : TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_SENT) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chat_sent, parent, false);
            return new SentViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chat_received, parent, false);
            return new ReceivedViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MessageItem item = messages.get(position);

        if (holder instanceof SentViewHolder) {
            SentViewHolder h = (SentViewHolder) holder;
            h.txtSentMessage.setText(item.getMessage());
            String status = item.isIs_read() ? "Read" : "Sent";
            h.txtSentMeta.setText(formatTime(item.getCreated_at()) + " • " + status);
        } else {
            ReceivedViewHolder h = (ReceivedViewHolder) holder;
            h.txtReceivedMessage.setText(item.getMessage());
            h.txtReceivedTime.setText(formatTime(item.getCreated_at()));
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class SentViewHolder extends RecyclerView.ViewHolder {
        TextView txtSentMessage, txtSentMeta;

        SentViewHolder(@NonNull View itemView) {
            super(itemView);
            txtSentMessage = itemView.findViewById(R.id.txtSentMessage);
            txtSentMeta = itemView.findViewById(R.id.txtSentMeta);
        }
    }

    static class ReceivedViewHolder extends RecyclerView.ViewHolder {
        TextView txtReceivedMessage, txtReceivedTime;

        ReceivedViewHolder(@NonNull View itemView) {
            super(itemView);
            txtReceivedMessage = itemView.findViewById(R.id.txtReceivedMessage);
            txtReceivedTime = itemView.findViewById(R.id.txtReceivedTime);
        }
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