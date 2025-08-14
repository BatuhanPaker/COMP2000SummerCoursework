package com.example.booksearchapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class BookEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String author;
    public boolean available;

    public BookEntity() {

    }

    public BookEntity(String title, String author, boolean available) {
        this.title = title;
        this.author = author;
        this.available = available;
    }
}
