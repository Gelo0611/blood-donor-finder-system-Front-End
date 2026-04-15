package com.example.blooddonorfinder.activities;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.models.BloodRequestItem;

import java.util.List;

public class BloodRequestAdapter extends ArrayAdapter<BloodRequestItem> {

    public BloodRequestAdapter(Context context, List<BloodRequestItem> requests) {
        super(context, 0, requests);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        BloodRequestItem item = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.activity_blood_request_item, parent, false);
        }

        TextView txtBloodType = convertView.findViewById(R.id.txtBloodType);
        TextView txtHospital = convertView.findViewById(R.id.txtHospital);
        TextView txtLocation = convertView.findViewById(R.id.txtLocation);
        TextView txtUrgency = convertView.findViewById(R.id.txtUrgency);
        TextView txtStatus = convertView.findViewById(R.id.txtStatus);

        if (item != null) {
            txtBloodType.setText(safe(item.getBlood_type()));
            txtHospital.setText("Hospital: " + safe(item.getHospital_name()));
            txtLocation.setText("Location: " + safe(item.getLocation()));
            txtUrgency.setText("Urgency: " + safe(item.getUrgency_level()));

            String status = safe(item.getStatus()).trim();
            if (status.isEmpty()) {
                status = "Pending";
            }

            txtStatus.setText(status.toUpperCase());
            applyStatusStyle(txtStatus, status.toLowerCase());
        }

        return convertView;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void applyStatusStyle(TextView textView, String status) {
        int color;

        if (status.contains("pending")) {
            color = 0xFFF57C00;
        } else if (status.contains("accepted")) {
            color = 0xFF1976D2;
        } else if (status.contains("completed")) {
            color = 0xFF388E3C;
        } else {
            color = 0xFF616161;
        }

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(20f);
        textView.setBackground(drawable);
    }
}