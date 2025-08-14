package com.example.booksearchapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookDao {


    @Query("SELECT * FROM books ORDER BY title ASC")
    List<BookEntity> getAll();


    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    BookEntity getById(int id);


    @Query("SELECT * FROM books WHERE title LIKE :q OR author LIKE :q ORDER BY title ASC")
    List<BookEntity> search(String q);

    @Insert
    long insert(BookEntity b);

    @Insert
    void insertAll(List<BookEntity> books);

    @Update
    int update(BookEntity b);

    @Delete
    int delete(BookEntity b);

    @Query("DELETE FROM books")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM books")
    int count();
}
