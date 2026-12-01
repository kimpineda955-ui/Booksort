package com.example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookDatabaseTest {
    @Test
    void addsBooksAndFindsTitlesIgnoringCase() {
        BookDatabase database = new BookDatabase();
        Book book = new Book("The Hobbit", "J.R.R. Tolkien");

        database.addBook(book);

        assertSame(book, database.findBook("the HOBBIT"));
        assertNull(database.findBook("Unknown"));
    }

    @Test
    void rejectsNullBooksAndNullSearchTitles() {
        BookDatabase database = new BookDatabase();

        assertThrows(NullPointerException.class, () -> database.addBook(null));
        assertThrows(NullPointerException.class, () -> database.findBook(null));
    }

    @Test
    void returnsAnUnmodifiableSnapshotOfAllBooks() {
        BookDatabase database = new BookDatabase();
        Book first = new Book("First", "Author");
        database.addBook(first);
        List<Book> snapshot = database.getAllBooks();

        assertEquals(1, snapshot.size());
        assertSame(first, snapshot.get(0));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(new Book("Other", "Author")));

        database.addBook(new Book("Second", "Author"));
        assertEquals(1, snapshot.size());
        assertEquals(2, database.getAllBooks().size());
    }
}
