package com.example.booksearchapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookFormActivity extends AppCompatActivity {

    private final ExecutorService IO = Executors.newSingleThreadExecutor();
    private BookDao dao;

    private EditText inputTitle, inputAuthor;
    private CheckBox chkAvailable;
    private Button btnSave, btnDelete;

    private int bookId = 0;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_form);

        ImageButton back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> onBackPressed());

        dao = AppDatabase.get(this).bookDao();

        inputTitle = findViewById(R.id.inputBookTitle);
        inputAuthor = findViewById(R.id.inputBookAuthor);
        chkAvailable = findViewById(R.id.chkAvailable);
        btnSave = findViewById(R.id.btnSaveBook);
        btnDelete = findViewById(R.id.btnDeleteBook);

        bookId = getIntent().getIntExtra("book_id", 0);
        btnDelete.setEnabled(bookId != 0);

        if (bookId != 0) {
            IO.execute(() -> {
                BookEntity match = null;
                for (BookEntity b : dao.getAll()) {
                    if (b.id == bookId) { match = b; break; }
                }
                BookEntity book = match;
                if (book != null) {
                    runOnUiThread(() -> {
                        inputTitle.setText(book.title);
                        inputAuthor.setText(book.author);
                        chkAvailable.setChecked(book.available);
                    });
                }
            });
        }

        btnSave.setOnClickListener(v -> {
            String title = inputTitle.getText().toString().trim();
            String author = inputAuthor.getText().toString().trim();
            boolean available = chkAvailable.isChecked();

            if (title.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Title and author are required", Toast.LENGTH_SHORT).show();
                return;
            }

            IO.execute(() -> {
                if (bookId == 0) {
                    dao.insert(new BookEntity(title, author, available));
                } else {
                    BookEntity b = new BookEntity(title, author, available);
                    b.id = bookId;
                    dao.update(b);
                }
                runOnUiThread(this::finish);
            });
        });

        btnDelete.setOnClickListener(v -> {
            if (bookId == 0) return;
            IO.execute(() -> {
                BookEntity toDelete = null;
                for (BookEntity b : dao.getAll()) {
                    if (b.id == bookId) { toDelete = b; break; }
                }
                if (toDelete != null) dao.delete(toDelete);
                runOnUiThread(this::finish);
            });
        });
    }
}
