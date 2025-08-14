package com.example.booksearchapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageMembersActivity extends AppCompatActivity {

    private EditText inputSearch;
    private RecyclerView recycler;
    private MemberListAdapter adapter;
    private List<Member> fullList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_members);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        inputSearch = findViewById(R.id.inputSearch);
        recycler    = findViewById(R.id.recycler);

        adapter = new MemberListAdapter(m -> {
            Intent i = new Intent(this, MemberFormActivity.class);
            i.putExtra("mode", "edit");
            i.putExtra("username", m.username);
            startActivity(i);
        });

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent i = new Intent(this, MemberFormActivity.class);
            i.putExtra("mode", "add");
            startActivity(i);
        });

        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override protected void onResume() {
        super.onResume();
        loadMembers();
    }

    private void loadMembers() {
        ApiClient.get().getMembers(new ApiClient.CB<List<Member>>() {
            @Override public void ok(List<Member> data) {
                fullList = data != null ? data : new ArrayList<>();
                runOnUiThread(() -> {
                    adapter.setItems(fullList);
                    filterList(inputSearch.getText() != null ? inputSearch.getText().toString() : "");
                });
            }
            @Override public void err(String message) {
                runOnUiThread(() ->
                        Toast.makeText(ManageMembersActivity.this, "Load failed: " + message, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void filterList(String q) {
        String needle = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            adapter.setItems(fullList);
            return;
        }
        List<Member> filtered = new ArrayList<>();
        for (Member m : fullList) {
            String name = ((m.firstname != null ? m.firstname : "") + " " + (m.lastname != null ? m.lastname : "")).toLowerCase(Locale.ROOT);
            String user = m.username != null ? m.username.toLowerCase(Locale.ROOT) : "";
            if (name.contains(needle) || user.contains(needle)) { filtered.add(m); }
        }
        adapter.setItems(filtered);
    }
}
