package com.example.booksearchapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageBooksActivity extends AppCompatActivity {

    private final ExecutorService IO = Executors.newSingleThreadExecutor();
    private BookDao dao;
    private BookListAdapter adapter;
    private EditText searchInput;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_books);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        dao = AppDatabase.get(this).bookDao();

        RecyclerView rv = findViewById(R.id.recyclerBooks);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookListAdapter(book -> {
            Intent i = new Intent(this, BookFormActivity.class);
            i.putExtra("book_id", book.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        ImageButton btnAdd = findViewById(R.id.btnAddBook);
        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, BookFormActivity.class)));

        searchInput = findViewById(R.id.searchBooks);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { loadBooks(); }
        });
    }

    @Override protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        final String q = "%" + searchInput.getText().toString().trim() + "%";
        IO.execute(() -> {
            List<BookEntity> list = searchInput.getText().toString().trim().isEmpty()
                    ? dao.getAll()
                    : dao.search(q);
            runOnUiThread(() -> adapter.submit(list));
        });
    }
}
