package com.eman.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvProfileName, tvProfileEmail, tvStatReported, tvStatFound;
    private MaterialButton btnLogout;
    private UserSessionManager sessionManager;
    private LostFoundDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new UserSessionManager(this);
        dbHelper = new LostFoundDbHelper(this);

        initViews();
        loadUserData();
        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvStatReported = findViewById(R.id.tv_stat_reported);
        tvStatFound = findViewById(R.id.tv_stat_found);
        btnLogout = findViewById(R.id.btn_logout);
    }

    private void loadUserData() {
        tvProfileName.setText(sessionManager.getUserName());
        tvProfileEmail.setText(sessionManager.getUserEmail());

        if (tvStatReported != null) {
            tvStatReported.setText(String.valueOf(dbHelper.getReportedCount()));
        }
        if (tvStatFound != null) {
            tvStatFound.setText(String.valueOf(dbHelper.getRecoveredCount()));
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> performLogout());
    }

    private void performLogout() {
        sessionManager.logout();
        Toast.makeText(this, getString(R.string.msg_logged_out), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}