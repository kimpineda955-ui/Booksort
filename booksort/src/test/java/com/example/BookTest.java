package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookTest {
    @Test
    void twoArgumentConstructorDefaultsToWantToRead() {
        Book book = new Book("Dune", "Frank Herbert");

        assertEquals("Dune", book.getTitle());
        assertEquals("Frank Herbert", book.getAuthor());
        assertEquals(Book.WANT_TO_READ, book.getActivityStatus());
    }

    @Test
    void threeArgumentConstructorSetsAllFields() {
        Book book = new Book("Dune", "Frank Herbert", Book.COMPLETED);

        assertEquals("Dune", book.getTitle());
        assertEquals("Frank Herbert", book.getAuthor());
        assertEquals(Book.COMPLETED, book.getActivityStatus());
    }

    @Test
    void settersUpdateFields() {
        Book book = new Book("Old Title", "Old Author");

        book.setTitle("New Title");
        book.setAuthor("New Author");
        book.setActivityStatus(Book.ON_HOLD);

        assertEquals("New Title", book.getTitle());
        assertEquals("New Author", book.getAuthor());
        assertEquals(Book.ON_HOLD, book.getActivityStatus());
    }

    @Test
    void rejectsNullOrBlankTitleAndAuthor() {
        assertThrows(NullPointerException.class, () -> new Book(null, "Author"));
        assertThrows(IllegalArgumentException.class, () -> new Book("  ", "Author"));
        assertThrows(NullPointerException.class, () -> new Book("Title", null));
        assertThrows(IllegalArgumentException.class, () -> new Book("Title", "\t"));

        Book book = new Book("Title", "Author");
        assertThrows(NullPointerException.class, () -> book.setTitle(null));
        assertThrows(IllegalArgumentException.class, () -> book.setAuthor(" "));
    }

    @Test
    void acceptsOnlyTheFiveSupportedStatuses() {
        String[] statuses = {
                Book.CURRENTLY_READING,
                Book.WANT_TO_READ,
                Book.COMPLETED,
                Book.ON_HOLD,
                Book.ABANDONED
        };
        Book book = new Book("Title", "Author");

        for (String status : statuses) {
            book.setActivityStatus(status);
            assertEquals(status, book.getActivityStatus());
        }

        assertThrows(IllegalArgumentException.class, () -> book.setActivityStatus("Reading"));
        assertThrows(IllegalArgumentException.class, () -> book.setActivityStatus(null));
        assertThrows(IllegalArgumentException.class, () -> new Book("Title", "Author", "Reading"));
    }

    @Test
    void toStringIncludesTitleAuthorAndStatus() {
        Book book = new Book("Dune", "Frank Herbert", Book.COMPLETED);

        assertEquals("\"Dune\" by Frank Herbert [Completed]", book.toString());
    }
}
