package com.example.blooddonorfinder.activities;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.models.NotificationItem;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public class NotificationAdapter extends ArrayAdapter<NotificationItem> {

    public NotificationAdapter(Context context, List<NotificationItem> notifications) {
        super(context, 0, notifications);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_notification, parent, false);

            holder = new ViewHolder();
            holder.cardContainer = convertView.findViewById(R.id.cardContainer);
            holder.txtIcon = convertView.findViewById(R.id.txtIcon);
            holder.txtTitle = convertView.findViewById(R.id.txtTitle);
            holder.txtMessage = convertView.findViewById(R.id.txtMessage);
            holder.txtDate = convertView.findViewById(R.id.txtDate);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        NotificationItem item = getItem(position);

        if (item != null) {
            String title = safeText(item.getTitle(), "Notification");
            String message = safeText(item.getMessage(), "No message available");
            String date = safeText(item.getCreated_at(), "No date");

            if ("chat".equalsIgnoreCase(item.getType()) && item.getMessageCount() > 1) {
                title = title + " (" + item.getMessageCount() + ")";
            }

            holder.txtTitle.setText(title);
            holder.txtMessage.setText(message);
            holder.txtDate.setText(date);
            holder.txtIcon.setText(getNotificationIcon(item));

            if (isUnread(item)) {
                holder.cardContainer.setBackgroundResource(R.drawable.bg_notification_highlight);
            } else {
                holder.cardContainer.setBackgroundResource(R.drawable.bg_card);
            }
        } else {
            holder.txtTitle.setText("Notification");
            holder.txtMessage.setText("No message available");
            holder.txtDate.setText("No date");
            holder.txtIcon.setText("🔔");
            holder.cardContainer.setBackgroundResource(R.drawable.bg_card);
        }

        return convertView;
    }

    private String safeText(String value, String fallback) {
        if (value == null || TextUtils.isEmpty(value.trim())) {
            return fallback;
        }
        return value.trim();
    }

    private String getNotificationIcon(NotificationItem item) {
        String type = item.getType().toLowerCase();
        String lowerTitle = item.getTitle().toLowerCase();

        if (type.contains("chat")) return "💬";
        if (lowerTitle.contains("approved")) return "✓";
        if (lowerTitle.contains("rejected")) return "!";
        if (lowerTitle.contains("match")) return "❤";
        if (lowerTitle.contains("request")) return "🩸";
        if (lowerTitle.contains("donation")) return "★";
        if (lowerTitle.contains("points")) return "★";
        return "🔔";
    }

    private boolean isUnread(NotificationItem item) {
        try {
            Method method = item.getClass().getMethod("getIs_read");
            Object value = method.invoke(item);
            return parseUnreadValue(value);
        } catch (Exception ignored) {
        }

        try {
            Method method = item.getClass().getMethod("getIsRead");
            Object value = method.invoke(item);
            return parseUnreadValue(value);
        } catch (Exception ignored) {
        }

        try {
            Method method = item.getClass().getMethod("isRead");
            Object value = method.invoke(item);
            if (value instanceof Boolean) {
                return !((Boolean) value);
            }
            return parseUnreadValue(value);
        } catch (Exception ignored) {
        }

        try {
            Field field = item.getClass().getDeclaredField("is_read");
            field.setAccessible(true);
            Object value = field.get(item);
            return parseUnreadValue(value);
        } catch (Exception ignored) {
        }

        try {
            Field field = item.getClass().getDeclaredField("isRead");
            field.setAccessible(true);
            Object value = field.get(item);
            return parseUnreadValue(value);
        } catch (Exception ignored) {
        }

        return false;
    }

    private boolean parseUnreadValue(Object value) {
        if (value == null) return false;

        if (value instanceof Integer) {
            return ((Integer) value) == 0;
        }

        if (value instanceof Long) {
            return ((Long) value) == 0L;
        }

        if (value instanceof Boolean) {
            return !((Boolean) value);
        }

        String str = String.valueOf(value).trim();
        return str.equals("0") || str.equalsIgnoreCase("false");
    }

    static class ViewHolder {
        LinearLayout cardContainer;
        TextView txtIcon, txtTitle, txtMessage, txtDate;
    }
}