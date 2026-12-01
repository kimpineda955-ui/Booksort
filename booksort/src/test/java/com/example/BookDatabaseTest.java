package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class BookDatabaseTest {

    @Test
    void addsBookThatIsNotAlreadyInCollection() {
        BookDatabase database = new BookDatabase();
        Book book = new Book("Dune", "Frank Herbert");

        database.addBook(book);

        assertEquals(1, database.getAllBooks().size());
        assertSame(book, database.getAllBooks().get(0));
    }

    @Test
    void preventsAddingExactSameBookTwice() {
        BookDatabase database = new BookDatabase();
        Book book = new Book("Dune", "Frank Herbert");

        database.addBook(book);
        database.addBook(book);

        assertEquals(1, database.getAllBooks().size());
    }

    @Test
    void preventsAddingSeparateBookWithSameTitleAndAuthor() {
        BookDatabase database = new BookDatabase();

        database.addBook(new Book("Dune", "Frank Herbert"));
        database.addBook(new Book("Dune", "Frank Herbert"));

        assertEquals(1, database.getAllBooks().size());
    }

    @Test
    void addsBooksWhenTitleOrAuthorIsDifferent() {
        BookDatabase database = new BookDatabase();

        database.addBook(new Book("Dune", "Frank Herbert"));
        database.addBook(new Book("Foundation", "Frank Herbert"));
        database.addBook(new Book("Dune", "Arthur C. Clarke"));

        assertEquals(3, database.getAllBooks().size());
    }
}
