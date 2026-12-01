package com.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Provides storage and lookup operations for books.
 */
public class BookDatabase {
    private final List<Book> books = new ArrayList<>();

    /**
     * Adds a book to the database.
     *
     * @param book the book to add
     */
    public void addBook(Book book) {
        Book candidate = Objects.requireNonNull(book, "book cannot be null");
        for (Book existingBook : books) {
            if (existingBook == candidate
                    || (existingBook.getTitle().equalsIgnoreCase(candidate.getTitle())
                    && existingBook.getAuthor().equalsIgnoreCase(candidate.getAuthor()))) {
                return;
            }
        }
        books.add(candidate);
    }

    /**
     * Finds a book by title, ignoring letter case.
     *
     * @param title the title to search for
     * @return the matching book, or {@code null} if no match is found
     */
    public Book findBook(String title) {
        Objects.requireNonNull(title, "title cannot be null");
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title)) {
                return book;
            }
        }
        return null;
    }
    /**
     * Searches for books whose titles contain the search term.
     *
     * @param searchTerm the text to search for in book titles
     * @return a list of books with matching titles
     */
    public List<Book> searchBooks(String searchTerm) {
        Objects.requireNonNull(searchTerm, "searchTerm cannot be null");

        List<Book> matchingBooks = new ArrayList<>();

        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(searchTerm.toLowerCase())) {
                matchingBooks.add(book);
            }
        }

        return matchingBooks;
    }

    /**
 * Filters books by their reading activity status.
 *
 * @param status the activity status to filter by
 * @return a list of books with the requested status
 */
public List<Book> filterByActivityStatus(String status) {
    Book.validateActivityStatus(status);

    List<Book> matchingBooks = new ArrayList<>();

    for (Book book : books) {
        if (book.getActivityStatus().equals(status)) {
            matchingBooks.add(book);
        }
    }

    return matchingBooks;
}
    
    /**
     * Returns all books currently stored in the database.
     *
     * @return an unmodifiable list containing all books
     */
    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(new ArrayList<>(books));
    }
}
