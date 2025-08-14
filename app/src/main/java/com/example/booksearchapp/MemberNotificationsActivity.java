package com.example.booksearchapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MemberNotificationsActivity extends AppCompatActivity {

    private Switch switchReceive;
    private RecyclerView recycler;
    private TextView empty;
    private NotificationAdapter adapter;

    private String username;
    private SharedPreferences prefs;

    private static final String PREFS = "booksearch_prefs";
    private static final String KEY_NOTIFY = "notify_enabled_";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_notifications);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        username = getIntent().getStringExtra("username");
        if (username == null || username.isEmpty()) username = "john123";

        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        switchReceive = findViewById(R.id.switchReceive);
        recycler      = findViewById(R.id.recyclerNotifications);
        empty         = findViewById(R.id.empty);

        boolean enabled = prefs.getBoolean(KEY_NOTIFY + username, true);
        switchReceive.setChecked(enabled);
        switchReceive.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(KEY_NOTIFY + username, isChecked).apply()
        );

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter();
        recycler.setAdapter(adapter);

        loadNotifications();
    }

    private void loadNotifications() {
        ApiClient.get().getNotifications(username, new ApiClient.CB<List<NotificationItem>>() {
            @Override public void ok(List<NotificationItem> data) { showList(data); }
            @Override public void err(String message) {
                ApiClient.get().getIssuedBooks(username, new ApiClient.CB<List<BookIssue>>() {
                    @Override public void ok(List<BookIssue> issued) {
                        List<NotificationItem> built = new ArrayList<>();
                        long now = System.currentTimeMillis();
                        for (BookIssue bi : issued) {
                            String msg = "Approved: \"" + bi.book_title + "\" (Issue " + bi.issue_date + ")";
                            built.add(new NotificationItem(msg, now));
                        }
                        if (built.isEmpty()) {
                            runOnUiThread(() -> {
                                empty.setText("No notifications yet.");
                                empty.setVisibility(android.view.View.VISIBLE);
                                adapter.setItems(built);
                            });
                        } else {
                            showList(built);
                        }
                    }
                    @Override public void err(String m2) {
                        runOnUiThread(() -> {
                            empty.setText("No notifications yet.");
                            empty.setVisibility(android.view.View.VISIBLE);
                            adapter.setItems(new ArrayList<>());
                            Toast.makeText(MemberNotificationsActivity.this,
                                    "Couldn’t load notifications: " + message,
                                    Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            }
        });
    }

    private void showList(List<NotificationItem> list) {
        runOnUiThread(() -> {
            adapter.setItems(list);
            empty.setVisibility(list.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
        });
    }
}
