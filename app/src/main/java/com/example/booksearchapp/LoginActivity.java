package com.example.booksearchapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {


    private final Map<String, String> memberPasswords = new HashMap<>();
    private final Map<String, String> staffPasswords  = new HashMap<>();

    private EditText usernameInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        memberPasswords.put("john123", "pass123");
        memberPasswords.put("katie7", "katiepass");
        memberPasswords.put("sam88", "sam88");

        staffPasswords.put("librarian1", "libpass1");
        staffPasswords.put("admin", "admin123");

        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        Button loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String u = usernameInput.getText().toString().trim().toLowerCase();
        String p = passwordInput.getText().toString();


        if (staffPasswords.containsKey(u) && staffPasswords.get(u).equals(p)) {

            startActivity(new Intent(this, StaffHomeActivity.class));
            return;
        }


        if (memberPasswords.containsKey(u) && memberPasswords.get(u).equals(p)) {

            Intent i = new Intent(this, MemberHomeActivity.class);
            i.putExtra("username", u);
            startActivity(i);
            return;
        }


        Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
    }
}
