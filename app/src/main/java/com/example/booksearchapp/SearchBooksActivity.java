package com.example.booksearchapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchBooksActivity extends AppCompatActivity {

    private final ExecutorService IO = Executors.newSingleThreadExecutor();
    private AppDatabase db;
    private BookListAdapter adapter;
    private EditText searchInput;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_books);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        username = getIntent().getStringExtra("username");
        if (username == null || username.isEmpty()) username = "john123";

        db = AppDatabase.get(this);

        RecyclerView rv = findViewById(R.id.recyclerBooksSearch);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookListAdapter(book -> {
            new AlertDialog.Builder(this)
                    .setTitle("Request this book?")
                    .setMessage("“" + book.title + "” by " + book.author)
                    .setPositiveButton("Request", (d, w) -> requestBook(book))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        rv.setAdapter(adapter);

        searchInput = findViewById(R.id.searchBooksInput);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { loadBooks(); }
        });

        loadBooks();
    }

    private void loadBooks() {
        final String query = "%" + searchInput.getText().toString().trim() + "%";
        IO.execute(() -> {
            List<BookEntity> found = searchInput.getText().toString().trim().isEmpty()
                    ? db.bookDao().getAll()
                    : db.bookDao().search(query);
            runOnUiThread(() -> adapter.submit(found));
        });
    }

    private void requestBook(BookEntity book) {
        String issueDate = today();
        String returnDate = plusDays(7);

        ApiClient.get().bookBook(username, book.title, issueDate, returnDate, new ApiClient.CB<String>() {
            @Override public void ok(String msg) {
                runOnUiThread(() -> Toast.makeText(SearchBooksActivity.this,
                        "Request sent. Awaiting approval.", Toast.LENGTH_SHORT).show());
            }
            @Override public void err(String message) {
                runOnUiThread(() -> Toast.makeText(SearchBooksActivity.this,
                        "Request failed: " + message, Toast.LENGTH_LONG).show());
            }
        });
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime());
    }
    private String plusDays(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }
}
