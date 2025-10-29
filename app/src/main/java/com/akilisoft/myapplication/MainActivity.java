package com.akilisoft.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnScan, btnLogout;
    private TextView tvWelcome, tvLastText;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences("OCRAppPrefs", MODE_PRIVATE);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvLastText = findViewById(R.id.tvLastText);
        btnScan = findViewById(R.id.btnScan);
        btnLogout = findViewById(R.id.btnLogout);

        String email = sharedPreferences.getString("email", "Utilisateur");
        tvWelcome.setText("Bienvenue, " + email);

        loadLastText();

        btnScan.setOnClickListener(v -> openScanScreen());
        btnLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLastText();
    }

    private void loadLastText() {
        String lastText = sharedPreferences.getString("lastExtractedText", "");
        if (!lastText.isEmpty()) {
            tvLastText.setText("Dernier texte extrait:\n" + lastText);
        } else {
            tvLastText.setText("Aucun texte extrait récemment");
        }
    }

    private void openScanScreen() {
        Intent intent = new Intent(MainActivity.this, ScanActivity.class);
        startActivity(intent);
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", false);
        editor.apply();

        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}