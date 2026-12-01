package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookManagerTest {
    @Test
    void constructorRequiresDatabase() {
        assertThrows(NullPointerException.class, () -> new BookManager(null));
    }

    @Test
    void addsBooksToItsDatabase() {
        BookDatabase database = new BookDatabase();
        BookManager manager = new BookManager(database);
        Book book = new Book("The Hobbit", "J.R.R. Tolkien");

        manager.addBook(book);

        assertEquals(1, database.getAllBooks().size());
        assertEquals(book, database.findBook("The Hobbit"));
    }

    @Test
    void updatesBookStatusAndRejectsInvalidUpdates() {
        BookManager manager = new BookManager(new BookDatabase());
        Book book = new Book("The Hobbit", "J.R.R. Tolkien");
        String[] statuses = {
                Book.CURRENTLY_READING,
                Book.WANT_TO_READ,
                Book.COMPLETED,
                Book.ON_HOLD,
                Book.ABANDONED
        };

        for (String status : statuses) {
            manager.updateStatus(book, status);
            assertEquals(status, book.getActivityStatus());
        }

        assertThrows(NullPointerException.class, () -> manager.updateStatus(null, Book.COMPLETED));
        assertThrows(IllegalArgumentException.class, () -> manager.updateStatus(book, "Invalid"));
    }
}
