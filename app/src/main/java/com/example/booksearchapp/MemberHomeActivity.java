package com.example.booksearchapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MemberHomeActivity extends AppCompatActivity {
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_home);

        username = getIntent().getStringExtra("username");

        findViewById(R.id.btnIssued).setOnClickListener(v -> {
            Intent i = new Intent(this, IssuedBooksActivity.class);
            i.putExtra("username", username);
            startActivity(i);
        });

        findViewById(R.id.btnProfile).setOnClickListener(v -> {
            Intent i = new Intent(this, MemberProfileActivity.class);
            i.putExtra("username", username);
            startActivity(i);
        });

        findViewById(R.id.btnNotifications).setOnClickListener(v -> {
            Intent i = new Intent(this, MemberNotificationsActivity.class);
            i.putExtra("username", username);
            startActivity(i);
        });

        findViewById(R.id.btnSearchBooks).setOnClickListener(v -> {
            Intent i = new Intent(this, SearchBooksActivity.class);
            i.putExtra("username", username);
            startActivity(i);
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
