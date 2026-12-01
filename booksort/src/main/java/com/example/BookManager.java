package com.example;

import java.util.Objects;

/**
 * Coordinates book operations through a {@link BookDatabase}.
 */
public class BookManager {
    private final BookDatabase database;

    /**
     * Creates a book manager backed by the specified database.
     *
     * @param database the database to use
     */
    public BookManager(BookDatabase database) {
        this.database = Objects.requireNonNull(database, "database cannot be null");
    }

    /**
     * Adds a book to the managed database.
     *
     * @param book the book to add
     */
    public void addBook(Book book) {
        database.addBook(book);
    }

    /**
     * Updates the reading activity status of a book.
     *
     * @param book the book whose status will be updated
     * @param status the new activity status
     */
    public void updateStatus(Book book, String status) {
        Objects.requireNonNull(book, "book cannot be null");
        book.setActivityStatus(status);
    }
}
