package com.example.booksearchapp;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = { BookEntity.class }, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract BookDao bookDao();

    private static volatile AppDatabase INSTANCE;
    private static final ExecutorService DB_EXEC = Executors.newSingleThreadExecutor();

    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "booksearch.db")
                            .fallbackToDestructiveMigration()
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);

                                    DB_EXEC.execute(() -> {
                                        BookDao dao = INSTANCE.bookDao();
                                        if (dao.count() == 0) {
                                            dao.insertAll(Arrays.asList(
                                                    new BookEntity("The Great Gatsby", "F. Scott Fitzgerald", true),
                                                    new BookEntity("To Kill a Mockingbird", "Harper Lee", true),
                                                    new BookEntity("1984", "George Orwell", true),
                                                    new BookEntity("Pride and Prejudice", "Jane Austen", true),
                                                    new BookEntity("The Hobbit", "J.R.R. Tolkien", true)
                                            ));
                                        }
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
