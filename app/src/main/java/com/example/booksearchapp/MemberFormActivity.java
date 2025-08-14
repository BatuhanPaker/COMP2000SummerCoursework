package com.example.booksearchapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MemberFormActivity extends AppCompatActivity {

    private EditText inputUsername, inputFirst, inputLast, inputEmail, inputContact;
    private Button btnSave, btnDelete;
    private String mode;
    private String username;
    private Member editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_form);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        inputUsername = findViewById(R.id.inputUsername);
        inputFirst    = findViewById(R.id.inputFirst);
        inputLast     = findViewById(R.id.inputLast);
        inputEmail    = findViewById(R.id.inputEmail);
        inputContact  = findViewById(R.id.inputContact);
        btnSave       = findViewById(R.id.btnSave);
        btnDelete     = findViewById(R.id.btnDelete);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "add";
        username = getIntent().getStringExtra("username");

        if ("edit".equalsIgnoreCase(mode) && !TextUtils.isEmpty(username)) {
            inputUsername.setEnabled(false);
            ApiClient.get().getMemberProfile(username, new ApiClient.CB<Member>() {
                @Override public void ok(Member m) {
                    editing = m;
                    runOnUiThread(() -> fillForm(m));
                }
                @Override public void err(String message) {
                    runOnUiThread(() ->
                            Toast.makeText(MemberFormActivity.this, "Load failed: " + message, Toast.LENGTH_LONG).show());
                }
            });
        } else {
            btnDelete.setEnabled(false);
        }

        btnSave.setOnClickListener(v -> {
            String u = inputUsername.getText().toString().trim();
            String f = inputFirst.getText().toString().trim();
            String l = inputLast.getText().toString().trim();
            String e = inputEmail.getText().toString().trim();
            String c = inputContact.getText().toString().trim();

            if (u.isEmpty() && !"edit".equalsIgnoreCase(mode)) { inputUsername.setError("Required"); return; }
            if (f.isEmpty()) { inputFirst.setError("Required"); return; }
            if (l.isEmpty()) { inputLast.setError("Required"); return; }
            if (!e.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                inputEmail.setError("Invalid email"); return;
            }

            Member m = new Member();
            m.username = "edit".equalsIgnoreCase(mode) ? (editing != null ? editing.username : username) : u;
            m.firstname = f; m.lastname = l; m.email = e; m.contact = c;

            if ("edit".equalsIgnoreCase(mode)) {
                ApiClient.get().updateMemberProfile(m, new ApiClient.CB<String>() {
                    @Override public void ok(String msg) {
                        runOnUiThread(() -> { Toast.makeText(MemberFormActivity.this, "Updated", Toast.LENGTH_SHORT).show(); finish(); });
                    }
                    @Override public void err(String message) {
                        runOnUiThread(() ->
                                Toast.makeText(MemberFormActivity.this, "Update failed: " + message, Toast.LENGTH_LONG).show());
                    }
                });
            } else {
                ApiClient.get().addMember(m, new ApiClient.CB<String>() {
                    @Override public void ok(String msg) {
                        runOnUiThread(() -> { Toast.makeText(MemberFormActivity.this, "Added", Toast.LENGTH_SHORT).show(); finish(); });
                    }
                    @Override public void err(String message) {
                        runOnUiThread(() ->
                                Toast.makeText(MemberFormActivity.this, "Add failed: " + message, Toast.LENGTH_LONG).show());
                    }
                });
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (TextUtils.isEmpty(username)) {
                Toast.makeText(this, "No member loaded", Toast.LENGTH_SHORT).show();
                return;
            }
            ApiClient.get().deleteMember(username, new ApiClient.CB<String>() {
                @Override public void ok(String msg) {
                    runOnUiThread(() -> { Toast.makeText(MemberFormActivity.this, "Deleted", Toast.LENGTH_SHORT).show(); finish(); });
                }
                @Override public void err(String message) {
                    runOnUiThread(() ->
                            Toast.makeText(MemberFormActivity.this, "Delete failed: " + message, Toast.LENGTH_LONG).show());
                }
            });
        });
    }

    private void fillForm(Member m) {
        if (m == null) return;
        inputUsername.setText(m.username != null ? m.username : "");
        inputFirst.setText(m.firstname != null ? m.firstname : "");
        inputLast.setText(m.lastname != null ? m.lastname : "");
        inputEmail.setText(m.email != null ? m.email : "");
        inputContact.setText(m.contact != null ? m.contact : "");
    }
}
