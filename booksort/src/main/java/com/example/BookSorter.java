package com.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Provides operations for sorting lists of books without modifying the original lists.
 */
public class BookSorter {
    /**
     * Returns a copy of the books sorted alphabetically by title.
     *
     * @param books the books to sort
     * @return a sorted copy of the book list
     */
    public List<Book> sortByTitle(List<Book> books) {
        return sortedCopy(books, Comparator.comparing(
                Book::getTitle, String.CASE_INSENSITIVE_ORDER));
    }

    /**
     * Returns a copy of the books sorted alphabetically by author.
     *
     * @param books the books to sort
     * @return a sorted copy of the book list
     */
    public List<Book> sortByAuthor(List<Book> books) {
        return sortedCopy(books, Comparator.comparing(
                Book::getAuthor, String.CASE_INSENSITIVE_ORDER));
    }

    /**
     * Returns a copy of the books sorted alphabetically by activity status.
     *
     * @param books the books to sort
     * @return a sorted copy of the book list
     */
    public List<Book> sortByStatus(List<Book> books) {
        return sortedCopy(books, Comparator.comparing(
                Book::getActivityStatus, String.CASE_INSENSITIVE_ORDER));
    }

    private static List<Book> sortedCopy(List<Book> books, Comparator<Book> comparator) {
        Objects.requireNonNull(books, "books cannot be null");
        List<Book> sortedBooks = new ArrayList<>(books);
        sortedBooks.sort(comparator);
        return sortedBooks;
    }
}
