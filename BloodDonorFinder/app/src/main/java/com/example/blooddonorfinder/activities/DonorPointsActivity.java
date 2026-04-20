package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;

public class DonorPointsActivity extends AppCompatActivity {

    private TextView txtPointsValue, txtRankValue, txtProgressMessage, txtProgressPercent, txtRankBadge, txtRewardHint;
    private TextView txtRankNewDonor, txtRankActiveDonor, txtRankLifesaver,
            txtRankBloodChampion, txtRankEliteDonor, txtRankHeroDonor;
    private ImageButton btnBack;
    private ProgressBar progressHero;
    private Button btnRedeemReward;

    private LinearLayout cardNewDonor, cardActiveDonor, cardLifesaver,
            cardBloodChampion, cardEliteDonor, cardHeroDonor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_points);

        btnBack = findViewById(R.id.btnBack);
        btnRedeemReward = findViewById(R.id.btnRedeemReward);

        txtPointsValue = findViewById(R.id.txtPointsValue);
        txtRankValue = findViewById(R.id.txtRankValue);
        txtProgressMessage = findViewById(R.id.txtProgressMessage);
        txtProgressPercent = findViewById(R.id.txtProgressPercent);
        txtRankBadge = findViewById(R.id.txtRankBadge);
        txtRewardHint = findViewById(R.id.txtRewardHint);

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

        btnRedeemReward.setOnClickListener(v -> {
            Intent intent = new Intent(DonorPointsActivity.this, RedeemRewardActivity.class);
            startActivity(intent);
        });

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
        setRewardHintAndButton(donorPoints);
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

    private void setRewardHintAndButton(int points) {
        if (points >= 150) {
            btnRedeemReward.setVisibility(Button.VISIBLE);
            txtRewardHint.setText("🎉 Congratulations! You unlocked your reward. Redeem it now!");
            txtRewardHint.setTextColor(Color.WHITE);
            return;
        }

        btnRedeemReward.setVisibility(Button.GONE);

        int remaining = 150 - points;

        if (points >= 140) {
            txtRewardHint.setText("🔥 Almost there! Just " + remaining + " more points to unlock your reward!");
        } else if (points >= 100) {
            txtRewardHint.setText("🎁 Reach 150 points to unlock your Hero Donor reward. Only " + remaining + " points left!");
        } else if (points >= 60) {
            txtRewardHint.setText("Keep donating! Earn " + remaining + " more points to unlock your reward 🎁");
        } else if (points >= 30) {
            txtRewardHint.setText("Great progress! Reach 150 points to unlock a reward 🎁");
        } else if (points >= 10) {
            txtRewardHint.setText("You are on your way! Keep earning points to unlock your reward 🎁");
        } else {
            txtRewardHint.setText("Start earning points and reach 150 to unlock your reward 🎁");
        }

        txtRewardHint.setTextColor(Color.WHITE);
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
        if (points >= 150) return "You reached Hero Donor. You can now redeem your reward.";
        if (points >= 100) return "Earn " + (150 - points) + " points to become a Hero Donor";
        if (points >= 60) return "Earn " + (100 - points) + " points to become an Elite Donor";
        if (points >= 30) return "Earn " + (60 - points) + " points to become a Blood Champion";
        if (points >= 10) return "Earn " + (30 - points) + " points to become a Lifesaver";
        return "Earn " + (10 - points) + " points to become an Active Donor";
    }
}