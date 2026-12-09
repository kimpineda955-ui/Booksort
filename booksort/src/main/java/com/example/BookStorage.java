package com.example;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Loads and saves the book collection as a UTF-8 CSV file.
 */
public class BookStorage {
    private static final String[] HEADER = {"title", "author", "activityStatus"};

    private final Path filePath;

    /**
     * Creates a BookStorage instance using the specified CSV file path.
     *
     * @param filePath the path to the CSV file used to store books
     */

    public BookStorage(Path filePath) {
        this.filePath = filePath;
    }

        /**
     * Loads books from the CSV file.
     * Removes duplicate books and validates the CSV data.
     *
     * @return a list of loaded books
     * @throws IOException if the file cannot be read or contains invalid data
     */

    public List<Book> loadBooks() throws IOException {
        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }

        List<List<String>> records;
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            records = readRecords(reader);
        }

        if (records.isEmpty() || !records.get(0).equals(List.of(HEADER))) {
            throw new IOException("The CSV file is missing the expected header.");
        }

        List<Book> books = new ArrayList<>();
        Set<String> seenBooks = new HashSet<>();
        for (int i = 1; i < records.size(); i++) {
            List<String> record = records.get(i);
            int recordNumber = i + 1;
            if (record.size() == 1 && record.get(0).isEmpty()) {
                continue;
            }
            if (record.size() != HEADER.length) {
                throw new IOException("Expected three fields in CSV record " + recordNumber + ".");
            }

            Book book;
            try {
                book = new Book(record.get(0), record.get(1), record.get(2));
            } catch (IllegalArgumentException exception) {
                throw new IOException(
                        "Invalid book data in CSV record " + recordNumber + ": "
                                + exception.getMessage(),
                        exception);
            }

            String duplicateKey = book.getTitle().toLowerCase(Locale.ROOT)
                    + "\u0000" + book.getAuthor().toLowerCase(Locale.ROOT);
            if (seenBooks.add(duplicateKey)) {
                books.add(book);
            }
        }
        return books;
    }

        /**
     * Saves the provided books to the CSV file using UTF-8 encoding.
     *
     * @param books the list of books to save
     * @throws IOException if an error occurs while writing the file
     */
    
    public void saveBooks(List<Book> books) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {
            writeRecord(writer, List.of(HEADER));
            for (Book book : books) {
                writeRecord(writer, List.of(
                        book.getTitle(),
                        book.getAuthor(),
                        book.getActivityStatus()));
            }
        }
    }

    private List<List<String>> readRecords(Reader source) throws IOException {
        PushbackReader reader = new PushbackReader(source, 1);
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean afterClosingQuote = false;
        int value;

        while ((value = reader.read()) != -1) {
            char character = (char) value;
            if (inQuotes) {
                if (character == '"') {
                    int next = reader.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        inQuotes = false;
                        afterClosingQuote = true;
                        if (next != -1) {
                            reader.unread(next);
                        }
                    }
                } else {
                    field.append(character);
                }
                continue;
            }

            if (afterClosingQuote) {
                if (character == ',') {
                    addField(record, field);
                    afterClosingQuote = false;
                } else if (character == '\n' || character == '\r') {
                    addField(record, field);
                    records.add(record);
                    record = new ArrayList<>();
                    afterClosingQuote = false;
                    consumeLineFeedAfterCarriageReturn(reader, character);
                } else {
                    throw new IOException("Unexpected character after a quoted CSV field.");
                }
            } else if (character == '"') {
                if (field.length() != 0) {
                    throw new IOException("Unexpected quote in an unquoted CSV field.");
                }
                inQuotes = true;
            } else if (character == ',') {
                addField(record, field);
            } else if (character == '\n' || character == '\r') {
                addField(record, field);
                records.add(record);
                record = new ArrayList<>();
                consumeLineFeedAfterCarriageReturn(reader, character);
            } else {
                field.append(character);
            }
        }

        if (inQuotes) {
            throw new IOException("The CSV file contains an unterminated quoted field.");
        }
        if (afterClosingQuote || field.length() > 0 || !record.isEmpty()) {
            addField(record, field);
            records.add(record);
        }
        return records;
    }

    private void consumeLineFeedAfterCarriageReturn(PushbackReader reader, char character)
            throws IOException {
        if (character == '\r') {
            int next = reader.read();
            if (next != '\n' && next != -1) {
                reader.unread(next);
            }
        }
    }

    private void addField(List<String> record, StringBuilder field) {
        record.add(field.toString());
        field.setLength(0);
    }

    private void writeRecord(BufferedWriter writer, List<String> fields) throws IOException {
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write('"');
            writer.write(fields.get(i).replace("\"", "\"\""));
            writer.write('"');
        }
        writer.newLine();
    }
}
