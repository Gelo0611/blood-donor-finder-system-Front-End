package com.example.blooddonorfinder.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;

public class DonorPointsActivity extends AppCompatActivity {

    private TextView txtPointsValue, txtRankValue, txtProgressMessage, txtProgressPercent, txtRankBadge;
    private TextView txtRankNewDonor, txtRankActiveDonor, txtRankLifesaver,
            txtRankBloodChampion, txtRankEliteDonor, txtRankHeroDonor;
    private ImageButton btnBack;
    private ProgressBar progressHero;

    private LinearLayout cardNewDonor, cardActiveDonor, cardLifesaver,
            cardBloodChampion, cardEliteDonor, cardHeroDonor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_points);

        btnBack = findViewById(R.id.btnBack);

        txtPointsValue = findViewById(R.id.txtPointsValue);
        txtRankValue = findViewById(R.id.txtRankValue);
        txtProgressMessage = findViewById(R.id.txtProgressMessage);
        txtProgressPercent = findViewById(R.id.txtProgressPercent);
        txtRankBadge = findViewById(R.id.txtRankBadge);

        txtRankNewDonor = findViewById(R.id.txtRankNewDonor);
        txtRankActiveDonor = findViewById(R.id.txtRankActiveDonor);
        txtRankLifesaver = findViewById(R.id.txtRankLifesaver);
        txtRankBloodChampion = findViewById(R.id.txtRankBloodChampion);
        txtRankEliteDonor = findViewById(R.id.txtRankEliteDonor);
        txtRankHeroDonor = findViewById(R.id.txtRankHeroDonor);

        progressHero = findViewById(R.id.progressHero);

        cardNewDonor = findViewById(R.id.cardNewDonor);
        cardActiveDonor = findViewById(R.id.cardActiveDonor);
        cardLifesaver = findViewById(R.id.cardLifesaver);
        cardBloodChampion = findViewById(R.id.cardBloodChampion);
        cardEliteDonor = findViewById(R.id.cardEliteDonor);
        cardHeroDonor = findViewById(R.id.cardHeroDonor);

        btnBack.setOnClickListener(v -> finish());

        loadPointsData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPointsData();
    }

    private void loadPointsData() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int donorPoints = prefs.getInt("donor_points", 0);

        if (donorPoints < 0) donorPoints = 0;

        String rank = getDonorRank(donorPoints);
        String progressMessage = getProgressMessage(donorPoints);

        txtPointsValue.setText(String.valueOf(donorPoints));
        txtRankValue.setText(rank);
        txtProgressMessage.setText(progressMessage);

        setProgressSection(donorPoints);
        setRankBadge(rank);
        highlightCurrentRank(rank);
        highlightCurrentBadge(rank);
    }

    private void setProgressSection(int points) {
        int progressValue = Math.min(points, 150);
        progressHero.setMax(150);
        progressHero.setProgress(progressValue);

        int percent = (int) ((progressValue / 150.0f) * 100);
        txtProgressPercent.setText(percent + "% to Hero Donor");
    }

    private void setRankBadge(String rank) {
        txtRankBadge.setText(rank.toUpperCase());
    }

    private void highlightCurrentRank(String rank) {
        txtRankNewDonor.setAlpha(0.45f);
        txtRankActiveDonor.setAlpha(0.45f);
        txtRankLifesaver.setAlpha(0.45f);
        txtRankBloodChampion.setAlpha(0.45f);
        txtRankEliteDonor.setAlpha(0.45f);
        txtRankHeroDonor.setAlpha(0.45f);

        switch (rank) {
            case "New Donor":
                txtRankNewDonor.setAlpha(1.0f);
                break;
            case "Active Donor":
                txtRankActiveDonor.setAlpha(1.0f);
                break;
            case "Lifesaver":
                txtRankLifesaver.setAlpha(1.0f);
                break;
            case "Blood Champion":
                txtRankBloodChampion.setAlpha(1.0f);
                break;
            case "Elite Donor":
                txtRankEliteDonor.setAlpha(1.0f);
                break;
            case "Hero Donor":
                txtRankHeroDonor.setAlpha(1.0f);
                break;
        }
    }

    private void highlightCurrentBadge(String rank) {
        resetBadge(cardNewDonor);
        resetBadge(cardActiveDonor);
        resetBadge(cardLifesaver);
        resetBadge(cardBloodChampion);
        resetBadge(cardEliteDonor);
        resetBadge(cardHeroDonor);

        switch (rank) {
            case "New Donor":
                activateBadge(cardNewDonor);
                break;
            case "Active Donor":
                activateBadge(cardActiveDonor);
                break;
            case "Lifesaver":
                activateBadge(cardLifesaver);
                break;
            case "Blood Champion":
                activateBadge(cardBloodChampion);
                break;
            case "Elite Donor":
                activateBadge(cardEliteDonor);
                break;
            case "Hero Donor":
                activateBadge(cardHeroDonor);
                break;
        }
    }

    private void resetBadge(LinearLayout card) {
        card.setAlpha(0.45f);
        card.setScaleX(1f);
        card.setScaleY(1f);
    }

    private void activateBadge(LinearLayout card) {
        card.setAlpha(1.0f);
        card.setScaleX(1.05f);
        card.setScaleY(1.05f);
    }

    private String getDonorRank(int points) {
        if (points >= 150) return "Hero Donor";
        if (points >= 100) return "Elite Donor";
        if (points >= 60) return "Blood Champion";
        if (points >= 30) return "Lifesaver";
        if (points >= 10) return "Active Donor";
        return "New Donor";
    }

    private String getProgressMessage(int points) {
        if (points >= 150) {
            return "You reached the highest rank!";
        } else if (points >= 100) {
            return "Earn " + (150 - points) + " points to become a Hero Donor";
        } else if (points >= 60) {
            return "Earn " + (100 - points) + " points to become Elite Donor";
        } else if (points >= 30) {
            return "Earn " + (60 - points) + " points to become Blood Champion";
        } else if (points >= 10) {
            return "Earn " + (30 - points) + " points to become Lifesaver";
        } else {
            return "Earn " + (10 - points) + " points to become Active Donor";
        }
    }
}