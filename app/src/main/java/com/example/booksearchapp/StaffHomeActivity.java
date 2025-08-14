package com.example.booksearchapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class StaffHomeActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_home);

        findViewById(R.id.btnMembers).setOnClickListener(v ->
                startActivity(new Intent(this, ManageMembersActivity.class)));

        findViewById(R.id.btnManageBooks).setOnClickListener(v ->
                startActivity(new Intent(this, ManageBooksActivity.class)));

        findViewById(R.id.btnIssueReturn).setOnClickListener(v ->
                startActivity(new Intent(this, IssueReturnActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
