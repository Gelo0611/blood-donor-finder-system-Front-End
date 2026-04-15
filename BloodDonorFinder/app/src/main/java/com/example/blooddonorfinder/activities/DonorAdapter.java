package com.example.blooddonorfinder.activities;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.models.User;

import java.util.List;

public class DonorAdapter extends ArrayAdapter<User> {

    public DonorAdapter(Context context, List<User> donors) {
        super(context, 0, donors);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        User donor = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.activity_donor_item, parent, false);
        }

        TextView txtName = convertView.findViewById(R.id.txtName);
        TextView txtBloodType = convertView.findViewById(R.id.txtBloodType);
        TextView txtLocation = convertView.findViewById(R.id.txtLocation);
        TextView txtPhone = convertView.findViewById(R.id.txtPhone);

        if (donor != null) {
            txtName.setText(safeText(donor.getName(), "Unknown Donor"));
            txtBloodType.setText("Blood Type: " + safeText(donor.getBlood_type(), "N/A"));
            txtLocation.setText("Location: " + safeText(donor.getLocation(), "N/A"));
            txtPhone.setText("Phone: " + safeText(donor.getPhone(), "N/A"));
        } else {
            txtName.setText("Unknown Donor");
            txtBloodType.setText("Blood Type: N/A");
            txtLocation.setText("Location: N/A");
            txtPhone.setText("Phone: N/A");
        }

        return convertView;
    }

    private String safeText(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}