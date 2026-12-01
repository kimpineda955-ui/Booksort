package com.example;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a book with a title, author, and reading activity status.
 */
public class Book {
    public static final String CURRENTLY_READING = "Currently Reading";
    public static final String WANT_TO_READ = "Want to Read";
    public static final String COMPLETED = "Completed";
    public static final String ON_HOLD = "On Hold";
    public static final String ABANDONED = "Abandoned";

    private static final List<String> ACTIVITY_STATUSES = Collections.unmodifiableList(
            Arrays.asList(CURRENTLY_READING, WANT_TO_READ, COMPLETED, ON_HOLD, ABANDONED));

    private String title;
    private String author;
    private String activityStatus;

    /**
     * Creates a book with the specified title, author, and activity status.
     *
     * @param title the title of the book
     * @param author the author of the book
     * @param activityStatus the current reading activity status
     */
    public Book(String title, String author, String activityStatus) {
        setTitle(title);
        setAuthor(author);
        setActivityStatus(activityStatus);
    }

    /**
     * Creates a book with the specified title and author.
     * The activity status is initialized to {@link #WANT_TO_READ}.
     *
     * @param title the title of the book
     * @param author the author of the book
     */
    public Book(String title, String author) {
        this(title, author, WANT_TO_READ);
    }

    /**
     * Returns the title of this book.
     *
     * @return the book title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of this book.
     *
     * @param title the title to set
     */
    public void setTitle(String title) {
        this.title = requireText(title, "title");
    }

    /**
     * Returns the author of this book.
     *
     * @return the book author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Sets the author of this book.
     *
     * @param author the author to set
     */
    public void setAuthor(String author) {
        this.author = requireText(author, "author");
    }

    /**
     * Returns the reading activity status of this book.
     *
     * @return the activity status
     */
    public String getActivityStatus() {
        return activityStatus;
    }

    /**
     * Sets the reading activity status of this book.
     *
     * @param activityStatus the activity status to set
     */
    public void setActivityStatus(String activityStatus) {
        validateActivityStatus(activityStatus);
        this.activityStatus = activityStatus;
    }

    static List<String> getActivityStatuses() {
        return ACTIVITY_STATUSES;
    }

    static void validateActivityStatus(String status) {
        if (!ACTIVITY_STATUSES.contains(status)) {
            throw new IllegalArgumentException(
                    "Activity status must be one of: " + String.join(", ", ACTIVITY_STATUSES));
        }
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " cannot be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return value;
    }

    /**
     * Returns a text representation of this book.
     *
     * @return a string containing the title, author, and activity status
     */
    @Override
    public String toString() {
        return "\"" + title + "\" by " + author + " [" + activityStatus + "]";
    }
}
