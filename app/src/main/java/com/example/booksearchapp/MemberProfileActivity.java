package com.example.booksearchapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MemberProfileActivity extends AppCompatActivity {

    private EditText inputFirst, inputLast, inputEmail, inputPhone;
    private Button btnEdit, btnSave;
    private String username;
    private Member currentMember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_profile);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        username = getIntent().getStringExtra("username");
        if (username == null || username.isEmpty()) username = "john123";

        inputFirst = findViewById(R.id.inputFirst);
        inputLast  = findViewById(R.id.inputLast);
        inputEmail = findViewById(R.id.inputEmail);
        inputPhone = findViewById(R.id.inputPhone);
        btnEdit    = findViewById(R.id.btnEditProfile);
        btnSave    = findViewById(R.id.btnSaveProfile);

        setFieldsEnabled(false);

        ApiClient.get().getMemberProfile(username, new ApiClient.CB<Member>() {
            @Override public void ok(Member m) {
                currentMember = m;
                runOnUiThread(() -> showMemberDetails(m));
            }
            @Override public void err(String message) {
                runOnUiThread(() ->
                        Toast.makeText(MemberProfileActivity.this,
                                "Fetch failed: " + message, Toast.LENGTH_LONG).show());
            }
        });

        btnEdit.setOnClickListener(v -> {
            if (currentMember == null) {
                Toast.makeText(this, "Profile not loaded yet", Toast.LENGTH_SHORT).show();
                return;
            }
            setFieldsEnabled(true);
        });

        btnSave.setOnClickListener(v -> {
            if (currentMember == null) {
                Toast.makeText(this, "Profile not loaded yet", Toast.LENGTH_SHORT).show();
                return;
            }
            currentMember.firstname = safe(inputFirst);
            currentMember.lastname  = safe(inputLast);
            currentMember.email     = safe(inputEmail);
            currentMember.contact   = safe(inputPhone);
            if (currentMember.membership_end_date == null || currentMember.membership_end_date.isEmpty()) {
                currentMember.membership_end_date = "2025-12-31";
            }
            ApiClient.get().updateMemberProfile(currentMember, new ApiClient.CB<String>() {
                @Override public void ok(String msg) {
                    runOnUiThread(() -> {
                        Toast.makeText(MemberProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                        setFieldsEnabled(false);
                    });
                }
                @Override public void err(String message) {
                    runOnUiThread(() ->
                            Toast.makeText(MemberProfileActivity.this, "Update failed: " + message, Toast.LENGTH_LONG).show());
                }
            });
        });
    }

    private void showMemberDetails(Member m) {
        inputFirst.setText(m.firstname != null ? m.firstname : "");
        inputLast.setText(m.lastname != null ? m.lastname : "");
        inputEmail.setText(m.email != null ? m.email : "");
        inputPhone.setText(m.contact != null ? m.contact : "");
    }

    private void setFieldsEnabled(boolean enabled) {
        inputFirst.setEnabled(enabled);
        inputLast.setEnabled(enabled);
        inputEmail.setEnabled(enabled);
        inputPhone.setEnabled(enabled);
        btnSave.setEnabled(enabled);
        btnEdit.setEnabled(!enabled);
    }

    private String safe(EditText e) {
        return e.getText() != null ? e.getText().toString().trim() : "";
    }
}
