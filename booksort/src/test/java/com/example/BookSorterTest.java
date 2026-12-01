package com.example;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookSorterTest {
    private final BookSorter sorter = new BookSorter();

    @Test
    void sortsByTitleIgnoringCaseWithoutChangingInput() {
        List<Book> books = books();

        List<Book> sorted = sorter.sortByTitle(books);

        assertEquals(Arrays.asList("Alpha", "bravo", "Charlie", "delta", "Echo"), titles(sorted));
        assertEquals(Arrays.asList("delta", "Alpha", "Echo", "bravo", "Charlie"), titles(books));
        assertNotSame(books, sorted);
    }

    @Test
    void sortsByAuthorIgnoringCase() {
        List<Book> sorted = sorter.sortByAuthor(books());

        assertEquals(Arrays.asList("bravo", "Echo", "Alpha", "Charlie", "delta"), titles(sorted));
    }

    @Test
    void sortsByStatusAcrossAllFiveStatuses() {
        List<Book> sorted = sorter.sortByStatus(books());

        assertEquals(Arrays.asList("delta", "bravo", "Echo", "Alpha", "Charlie"), titles(sorted));
    }

    @Test
    void supportsEmptyListsAndRejectsNullLists() {
        assertEquals(0, sorter.sortByTitle(new ArrayList<Book>()).size());
        assertThrows(NullPointerException.class, () -> sorter.sortByTitle(null));
        assertThrows(NullPointerException.class, () -> sorter.sortByAuthor(null));
        assertThrows(NullPointerException.class, () -> sorter.sortByStatus(null));
    }

    private static List<Book> books() {
        return Arrays.asList(
                new Book("delta", "Zulu", Book.ABANDONED),
                new Book("Alpha", "mike", Book.ON_HOLD),
                new Book("Echo", "bravo", Book.CURRENTLY_READING),
                new Book("bravo", "ALICE", Book.COMPLETED),
                new Book("Charlie", "Oscar", Book.WANT_TO_READ));
    }

    private static List<String> titles(List<Book> books) {
        List<String> titles = new ArrayList<>();
        for (Book book : books) {
            titles.add(book.getTitle());
        }
        return titles;
    }
}
