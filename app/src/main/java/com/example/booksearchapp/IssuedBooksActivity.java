package com.example.booksearchapp;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class IssuedBooksActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issued_books);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        String u = getIntent().getStringExtra("username");
        if (u == null || u.isEmpty()) u = "john123";
        final String usernameForCall = u;

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        BookIssueAdapter adapter = new BookIssueAdapter();
        rv.setAdapter(adapter);

        ApiClient.get().getIssuedBooks(usernameForCall, new ApiClient.CB<List<BookIssue>>() {
            @Override public void ok(List<BookIssue> data) {
                adapter.setItems(data);
                if (data.isEmpty()) {
                    Toast.makeText(IssuedBooksActivity.this,
                            "No issued books for " + usernameForCall, Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void err(String message) {
                Toast.makeText(IssuedBooksActivity.this,
                        "API error: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
