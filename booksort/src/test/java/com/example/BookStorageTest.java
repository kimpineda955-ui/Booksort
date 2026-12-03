package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BookStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsBookFieldsIncludingCsvSpecialCharacters() throws IOException {
        BookStorage storage = new BookStorage(tempDir.resolve("books.csv"));
        Book book = new Book("A \"quoted\", title\ncontinued", "Author, Jr.", Book.ON_HOLD);

        storage.saveBooks(List.of(book));
        List<Book> loadedBooks = storage.loadBooks();

        assertEquals(1, loadedBooks.size());
        assertEquals(book.getTitle(), loadedBooks.get(0).getTitle());
        assertEquals(book.getAuthor(), loadedBooks.get(0).getAuthor());
        assertEquals(book.getActivityStatus(), loadedBooks.get(0).getActivityStatus());
    }

    @Test
    void ignoresDuplicateBooksWhenLoadingCsv() throws IOException {
        Path csvFile = tempDir.resolve("books.csv");
        Files.write(csvFile, Arrays.asList(
                "\"title\",\"author\",\"activityStatus\"",
                "\"Dune\",\"Frank Herbert\",\"Currently Reading\"",
                "\"dune\",\"FRANK HERBERT\",\"Completed\""),
                StandardCharsets.UTF_8);

        List<Book> loadedBooks = new BookStorage(csvFile).loadBooks();

        assertEquals(1, loadedBooks.size());
        assertEquals(Book.CURRENTLY_READING, loadedBooks.get(0).getActivityStatus());
    }

    @Test
    void returnsNoBooksWhenCsvFileDoesNotExist() throws IOException {
        BookStorage storage = new BookStorage(tempDir.resolve("missing.csv"));

        assertEquals(0, storage.loadBooks().size());
    }

    @Test
    void rejectsInvalidBookRecords() throws IOException {
        Path csvFile = tempDir.resolve("books.csv");
        Files.write(csvFile, Arrays.asList(
                "\"title\",\"author\",\"activityStatus\"",
                "\"Dune\",\"Frank Herbert\",\"Unknown\""),
                StandardCharsets.UTF_8);

        assertThrows(IOException.class, () -> new BookStorage(csvFile).loadBooks());
    }
}
