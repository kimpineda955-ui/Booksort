package com.example;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoryManagerTest {
    @Test
    void groupsBooksIntoAllFiveStatuses() {
        CategoryManager manager = new CategoryManager();
        Book currentlyReading = new Book("One", "Author", Book.CURRENTLY_READING);
        Book wantToRead = new Book("Two", "Author", Book.WANT_TO_READ);
        Book completed = new Book("Three", "Author", Book.COMPLETED);
        Book onHold = new Book("Four", "Author", Book.ON_HOLD);
        Book abandoned = new Book("Five", "Author", Book.ABANDONED);
        List<Book> books = Arrays.asList(currentlyReading, wantToRead, completed, onHold, abandoned);

        Map<String, List<Book>> groups = manager.groupByStatus(books);

        assertEquals(Arrays.asList(
                Book.CURRENTLY_READING,
                Book.WANT_TO_READ,
                Book.COMPLETED,
                Book.ON_HOLD,
                Book.ABANDONED), new ArrayList<>(groups.keySet()));
        assertSame(currentlyReading, groups.get(Book.CURRENTLY_READING).get(0));
        assertSame(wantToRead, manager.getBooksByStatus(Book.WANT_TO_READ).get(0));
        assertSame(completed, manager.getBooksByStatus(Book.COMPLETED).get(0));
        assertSame(onHold, manager.getBooksByStatus(Book.ON_HOLD).get(0));
        assertSame(abandoned, manager.getBooksByStatus(Book.ABANDONED).get(0));
    }

    @Test
    void initializesEmptyCategoriesAndReturnsCopies() {
        CategoryManager manager = new CategoryManager();

        assertEquals(0, manager.getBooksByStatus(Book.COMPLETED).size());

        Book book = new Book("Title", "Author", Book.COMPLETED);
        Map<String, List<Book>> groups = manager.groupByStatus(Arrays.asList(book));
        groups.get(Book.COMPLETED).clear();
        groups.remove(Book.ABANDONED);

        List<Book> statusBooks = manager.getBooksByStatus(Book.COMPLETED);
        statusBooks.clear();
        assertEquals(Arrays.asList(book), manager.getBooksByStatus(Book.COMPLETED));
        assertEquals(0, manager.getBooksByStatus(Book.ABANDONED).size());
    }

    @Test
    void rejectsNullInputNullBooksAndUnsupportedStatuses() {
        CategoryManager manager = new CategoryManager();

        assertThrows(NullPointerException.class, () -> manager.groupByStatus(null));
        assertThrows(NullPointerException.class, () -> manager.groupByStatus(Arrays.asList((Book) null)));
        assertThrows(IllegalArgumentException.class, () -> manager.getBooksByStatus("Invalid"));
        assertThrows(IllegalArgumentException.class, () -> manager.getBooksByStatus(null));
    }
}
