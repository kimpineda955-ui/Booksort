
package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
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
        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(new Book("Other", "Author")));

        database.addBook(new Book("Second", "Author"));
        assertEquals(1, snapshot.size());
        assertEquals(2, database.getAllBooks().size());
    }
}

