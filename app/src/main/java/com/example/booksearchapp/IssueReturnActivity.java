package com.example.booksearchapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class IssueReturnActivity extends AppCompatActivity {

    private RequestAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_return);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        RecyclerView rv = findViewById(R.id.recyclerRequests);
        rv.setLayoutManager(new LinearLayoutManager(this));
        empty = findViewById(R.id.empty);

        adapter = new RequestAdapter(new RequestAdapter.RequestAction() {
            @Override public void onApprove(RequestItem r) {
                ApiClient.get().approveRequest(r, new ApiClient.CB<String>() {
                    @Override public void ok(String data) {
                        runOnUiThread(() -> { Toast.makeText(IssueReturnActivity.this, "Approved", Toast.LENGTH_SHORT).show(); loadRequests(); });
                    }
                    @Override public void err(String message) {
                        runOnUiThread(() -> Toast.makeText(IssueReturnActivity.this, "Approve failed: " + message, Toast.LENGTH_LONG).show());
                    }
                });
            }
            @Override public void onDeny(RequestItem r) {
                ApiClient.get().denyRequest(r, new ApiClient.CB<String>() {
                    @Override public void ok(String data) {
                        runOnUiThread(() -> { Toast.makeText(IssueReturnActivity.this, "Denied", Toast.LENGTH_SHORT).show(); loadRequests(); });
                    }
                    @Override public void err(String message) {
                        runOnUiThread(() -> Toast.makeText(IssueReturnActivity.this, "Deny failed: " + message, Toast.LENGTH_LONG).show());
                    }
                });
            }
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btnRefresh).setOnClickListener(v -> loadRequests());
    }

    @Override protected void onResume() {
        super.onResume();
        loadRequests();
    }

    private void loadRequests() {
        ApiClient.get().getPendingRequests(new ApiClient.CB<List<RequestItem>>() {
            @Override public void ok(List<RequestItem> data) {
                runOnUiThread(() -> {
                    adapter.setItems(data);
                    empty.setVisibility(data == null || data.isEmpty() ? View.VISIBLE : View.GONE);
                });
            }
            @Override public void err(String message) {
                runOnUiThread(() -> {
                    adapter.setItems(java.util.Collections.emptyList());
                    empty.setVisibility(View.VISIBLE);
                    Toast.makeText(IssueReturnActivity.this, "Load failed: " + message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
