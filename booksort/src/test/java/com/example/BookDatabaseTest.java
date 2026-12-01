package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
    @Test
    void findsBooksUsingPartialTitle() {
        BookDatabase database = new BookDatabase();
        Book book = new Book("Harry Potter", "J.K. Rowling");

        database.addBook(book);

        assertEquals(1, database.searchBooks("Harry").size());
        assertSame(book, database.searchBooks("Harry").get(0));
    }

    @Test
    void findsMultipleBooksUsingPartialTitle() {
        BookDatabase database = new BookDatabase();

        database.addBook(new Book("Harry Potter", "J.K. Rowling"));
        database.addBook(new Book("Harry Potter and the Chamber of Secrets", "J.K. Rowling"));
        database.addBook(new Book("The Hobbit", "J.R.R. Tolkien"));

        assertEquals(2, database.searchBooks("Harry").size());
    }

    @Test
    void partialTitleSearchIgnoresCapitalization() {
        BookDatabase database = new BookDatabase();
        Book book = new Book("Harry Potter", "J.K. Rowling");

        database.addBook(book);

        assertSame(book, database.searchBooks("hArRy").get(0));
    }

    @Test
    void returnsEmptyListWhenPartialTitleDoesNotMatch() {
        BookDatabase database = new BookDatabase();

        database.addBook(new Book("Harry Potter", "J.K. Rowling"));

        assertEquals(0, database.searchBooks("Dune").size());
    }
        @Test
    void filtersBooksByCompletedStatus() {
        BookDatabase database = new BookDatabase();

        Book completedBook = new Book("Dune", "Frank Herbert", Book.COMPLETED);
        database.addBook(completedBook);
        database.addBook(new Book("The Hobbit", "J.R.R. Tolkien", Book.CURRENTLY_READING));

        List<Book> results = database.filterByActivityStatus(Book.COMPLETED);

        assertEquals(1, results.size());
        assertSame(completedBook, results.get(0));
    }

    @Test
    void filtersBooksByCurrentlyReadingStatus() {
        BookDatabase database = new BookDatabase();

        Book readingBook = new Book("Dune", "Frank Herbert", Book.CURRENTLY_READING);
        database.addBook(readingBook);
        database.addBook(new Book("The Hobbit", "J.R.R. Tolkien", Book.COMPLETED));

        List<Book> results = database.filterByActivityStatus(Book.CURRENTLY_READING);

        assertEquals(1, results.size());
        assertSame(readingBook, results.get(0));
    }

    @Test
    void returnsEmptyListWhenNoBooksHaveRequestedStatus() {
        BookDatabase database = new BookDatabase();

        database.addBook(new Book("Dune", "Frank Herbert", Book.COMPLETED));

        List<Book> results = database.filterByActivityStatus(Book.WANT_TO_READ);

        assertEquals(0, results.size());
    }

    @Test
    void rejectsInvalidActivityStatusWhenFiltering() {
        BookDatabase database = new BookDatabase();

        assertThrows(IllegalArgumentException.class,
                () -> database.filterByActivityStatus("Invalid Status"));
    }
}