/**
 * Provides the JavaFX user interface for the BookSort application.
 */

package com.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class App extends Application {
    private BookDatabase database;
    private BookManager bookManager;
    private BookStorage bookStorage;
    private VBox bookList;
    private TextField searchField;
    private final Map<String, Button> statusButtons = new LinkedHashMap<>();
    private Button allBooksButton;
    private String selectedStatus;

    @Override
    public void start(Stage primaryStage) {
        database = new BookDatabase();
        bookManager = new BookManager(database);
        bookStorage = new BookStorage(Paths.get("books.csv"));
        if (!loadSavedBooks()) {
            return;
        }

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F5EBDD;");
        root.setTop(createHeader());
        root.setLeft(createSidebar());
        root.setCenter(createMainContent(primaryStage));

        Scene scene = new Scene(root, 1100, 700);
        primaryStage.setTitle("BookSort - Your Reading Organizer");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(560);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createHeader() {
        Label title = new Label("BookSort 🎀");
        title.setStyle(
        "-fx-font-family: 'Georgia'; -fx-font-size: 30px; "
        + "-fx-font-weight: bold; -fx-text-fill: #F5EBDD;");

        Label subtitle = new Label("A little place for all your stories ♡");
        subtitle.setStyle(
        "-fx-font-family: 'Georgia'; -fx-font-size: 14px; "
        + "-fx-text-fill: #E8C5C8;");

        VBox branding = new VBox(4, title, subtitle);
        branding.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(branding);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 32, 20, 32));
        header.setStyle(
        "-fx-background-color: #743F50; "
        + "-fx-border-color: transparent transparent #D8C8B4 transparent; "
        + "-fx-border-width: 0 0 2px 0;");
        return header;
    }

    private VBox createSidebar() {
        Label heading = new Label("Reading Status");
       heading.setStyle(
        "-fx-font-family: 'Georgia'; -fx-font-size: 18px; "
        + "-fx-font-weight: bold; -fx-text-fill: #743F50;");

    allBooksButton = createStatusButton("All Books", null, "#743F50");
    VBox statuses = new VBox(8,
        allBooksButton,
        createStatusButton(Book.CURRENTLY_READING, Book.CURRENTLY_READING, "#B9878A"),
        createStatusButton(Book.WANT_TO_READ, Book.WANT_TO_READ, "#D8A6A8"),
        createStatusButton(Book.COMPLETED, Book.COMPLETED, "#743F50"),
        createStatusButton(Book.ON_HOLD, Book.ON_HOLD, "#A88B91"),
        createStatusButton(Book.ABANDONED, Book.ABANDONED, "#8C7777"));
        updateStatusButtonStyles();

        VBox sidebar = new VBox(20, heading, statuses);
        sidebar.setPrefWidth(245);
        sidebar.setMinWidth(210);
        sidebar.setPadding(new Insets(28, 20, 28, 24));
       sidebar.setStyle(
        "-fx-background-color: #F5EBDD; "
        + "-fx-border-color: transparent #D8C8B4 transparent transparent;");
        return sidebar;
    }

    private Button createStatusButton(String labelText, String status, String indicatorColor) {
        Circle indicator = new Circle(5, Color.web(indicatorColor));
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: #43516a;");

        HBox row = new HBox(12, indicator, label);
        row.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(row);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPadding(new Insets(10, 8, 10, 8));
        button.setOnAction(event -> {
            selectedStatus = status;
            updateStatusButtonStyles();
            refreshBookList(searchField.getText());
        });

        if (status != null) {
            statusButtons.put(status, button);
        }
        return button;
    }

    private void updateStatusButtonStyles() {
        allBooksButton.setStyle(statusButtonStyle(selectedStatus == null));
        for (Map.Entry<String, Button> entry : statusButtons.entrySet()) {
            entry.getValue().setStyle(statusButtonStyle(entry.getKey().equals(selectedStatus)));
        }
    }

    private String statusButtonStyle(boolean selected) {
        String backgroundColor = selected ? "#E8C5C8" : "transparent";
        return "-fx-background-color: " + backgroundColor
                + "; -fx-background-radius: 8px; -fx-cursor: hand;";
    }

    private void addSampleBooks() {
        bookManager.addBook(new Book("Dune", "Frank Herbert", Book.CURRENTLY_READING));
        bookManager.addBook(new Book("Pride and Prejudice", "Jane Austen", Book.WANT_TO_READ));
        bookManager.addBook(new Book("The Hobbit", "J.R.R. Tolkien", Book.COMPLETED));
        bookManager.addBook(new Book("Neuromancer", "William Gibson", Book.ON_HOLD));
        bookManager.addBook(new Book("Kindred", "Octavia E. Butler", Book.ABANDONED));
    }

    private boolean loadSavedBooks() {
        try {
            List<Book> savedBooks = bookStorage.loadBooks();
            for (Book book : savedBooks) {
                bookManager.addBook(book);
            }
            if (savedBooks.isEmpty()) {
                addSampleBooks();
                saveBooks();
            }
            return true;
        } catch (IOException exception) {
            showStorageError("load books.csv", exception);
            return false;
        }
    }

    private void saveBooks() {
        try {
            bookStorage.saveBooks(database.getAllBooks());
        } catch (IOException exception) {
            showStorageError("save books.csv", exception);
        }
    }

    private void showStorageError(String operation, IOException exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Book Storage Error");
        alert.setHeaderText("Unable to " + operation);
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }

    private BorderPane createMainContent(Stage ownerStage) {
        Label heading = new Label("My Books ♡");
        heading.setStyle(
        "-fx-font-family: 'Georgia'; "
        + "-fx-font-size: 27px; "
        + "-fx-font-weight: bold; "
        + "-fx-text-fill: #743F50;");

        searchField = new TextField();
        searchField.setPromptText("Search your books...");
        searchField.setPrefWidth(260);
        searchField.setStyle(
        "-fx-background-color: #FFF9F2; "
        + "-fx-border-color: #D8C8B4; "
        + "-fx-border-radius: 10px; "
        + "-fx-background-radius: 10px; "
        + "-fx-padding: 11px 14px; "
        + "-fx-font-family: 'Georgia'; "
        + "-fx-font-size: 13px; "
        + "-fx-text-fill: #743F50;");
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> refreshBookList(newValue));

        Button addButton = new Button("+ Add");
        addButton.setStyle(
        "-fx-background-color: #B9878A; "
        + "-fx-text-fill: #FFF9F2; "
        + "-fx-font-family: 'Georgia'; "
        + "-fx-font-size: 14px; "
        + "-fx-font-weight: bold; "
        + "-fx-background-radius: 10px; "
        + "-fx-padding: 11px 20px; "
        + "-fx-cursor: hand;");
        addButton.setOnAction(event -> showAddBookDialog(ownerStage));

        HBox actions = new HBox(12, searchField, addButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox toolbar = new HBox(24, heading, spacer(), actions);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        bookList = new VBox(12);
        bookList.setPadding(new Insets(16));
        refreshBookList("");

        ScrollPane contentArea = new ScrollPane(bookList);
        contentArea.setFitToWidth(true);
        contentArea.setStyle(
                "-fx-background-color: #ffffff; -fx-background: #ffffff; -fx-background-radius: 8px;");
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        VBox content = new VBox(24, toolbar, contentArea);
        content.setPadding(new Insets(32));
        return new BorderPane(content);
    }

    private void refreshBookList(String searchTerm) {
        List<Book> books;
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            books = database.getAllBooks();
        } else {
            books = database.searchBooks(searchTerm.trim());
        }

        bookList.getChildren().clear();
        for (Book book : books) {
            if (selectedStatus == null || selectedStatus.equals(book.getActivityStatus())) {
                bookList.getChildren().add(createBookRow(book));
            }
        }
    }

    private void showAddBookDialog(Stage ownerStage) {
        Dialog<Book> dialog = new Dialog<>();
        dialog.initOwner(ownerStage);
        dialog.setTitle("Add a Book");
        dialog.setHeaderText("Enter the details for your book.");
        dialog.getDialogPane().setStyle(
        "-fx-background-color: #F5EBDD; "
        + "-fx-border-color: #D8C8B4; "
        + "-fx-border-width: 2px;");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField titleField = new TextField();
        titleField.setPromptText("Book title");
        TextField authorField = new TextField();
        authorField.setPromptText("Author");
        ComboBox<String> statusBox = new ComboBox<>(
                FXCollections.observableArrayList(Book.getActivityStatuses()));
        statusBox.setValue(Book.WANT_TO_READ);
        statusBox.setMaxWidth(Double.MAX_VALUE);

        String fieldStyle =
        "-fx-background-color: #FFF9F2; "
        + "-fx-border-color: #D8C8B4; "
        + "-fx-border-radius: 8px; "
        + "-fx-background-radius: 8px; "
        + "-fx-padding: 9px; "
        + "-fx-font-family: 'Georgia'; "
        + "-fx-text-fill: #743F50;";

titleField.setStyle(fieldStyle);
authorField.setStyle(fieldStyle);
statusBox.setStyle(fieldStyle);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        Label titleLabel = new Label("Title");
Label authorLabel = new Label("Author");
Label statusLabel = new Label("Reading status");

String labelStyle =
        "-fx-font-family: 'Georgia'; "
        + "-fx-font-size: 14px; "
        + "-fx-font-weight: bold; "
        + "-fx-text-fill: #743F50;";

titleLabel.setStyle(labelStyle);
authorLabel.setStyle(labelStyle);
statusLabel.setStyle(labelStyle);

VBox form = new VBox(10,
        titleLabel, titleField,
        authorLabel, authorField,
        statusLabel, statusBox,
        errorLabel);
        form.setPadding(new Insets(8, 4, 4, 4));
        form.setPrefWidth(340);
        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == addButtonType) {
                return new Book(
                        titleField.getText().trim(),
                        authorField.getText().trim(),
                        statusBox.getValue());
            }
            return null;
        });

        dialog.setOnShown(event -> {
            Button addDialogButton =
                    (Button) dialog.getDialogPane().lookupButton(addButtonType);
            addDialogButton.addEventFilter(ActionEvent.ACTION, actionEvent -> {
                if (titleField.getText().trim().isEmpty()
                        || authorField.getText().trim().isEmpty()) {
                    errorLabel.setText("Please enter both a book title and an author.");
                    actionEvent.consume();
                } else {
                    errorLabel.setText("");
                }
                addDialogButton.setStyle(
        "-fx-background-color: #B9878A; "
        + "-fx-text-fill: white; "
        + "-fx-font-family: 'Georgia'; "
        + "-fx-font-weight: bold; "
        + "-fx-background-radius: 8px;");

Button cancelDialogButton =
        (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);

cancelDialogButton.setStyle(
        "-fx-background-color: #D8C8B4; "
        + "-fx-text-fill: #743F50; "
        + "-fx-font-family: 'Georgia'; "
        + "-fx-background-radius: 8px;");
            });
        });

        dialog.showAndWait().ifPresent(book -> {
            bookManager.addBook(book);
            saveBooks();
            searchField.clear();
            refreshBookList("");
        });
    }

    private HBox createBookRow(Book book) {
        Label title = new Label(book.getTitle());
        title.setStyle(
             "-fx-font-family: 'Georgia'; -fx-font-size: 17px; "
             + "-fx-font-weight: bold; -fx-text-fill: #743F50;");

        Label author = new Label(book.getAuthor());
        author.setStyle(
        "-fx-font-family: 'Georgia'; -fx-font-size: 13px; "
        + "-fx-text-fill: #9B777A;");

        VBox details = new VBox(5, title, author);
        HBox row = new HBox(16, details, spacer(), createStatusSelector(book));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 16, 14, 16));
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle(
        "-fx-background-color: #FFF9F2; "
        + "-fx-border-color: #D8C8B4; "
        + "-fx-border-width: 1px; "
        + "-fx-border-radius: 10px; "
        + "-fx-background-radius: 10px;");
        return row;
    }

    private ComboBox<String> createStatusSelector(Book book) {
        String status = book.getActivityStatus();
        ComboBox<String> statusSelector = new ComboBox<>(
                FXCollections.observableArrayList(Book.getActivityStatuses()));
        statusSelector.setValue(status);
        statusSelector.setPrefWidth(175);
        statusSelector.setStyle(
                "-fx-background-color: " + statusColor(status) + "; -fx-background-radius: 12px; "
                        + "-fx-font-size: 12px;");
        statusSelector.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
            }
        });
        statusSelector.setTooltip(new Tooltip("Change reading status"));
        statusSelector.setOnAction(event ->
                updateBookStatus(book, statusSelector.getValue()));
        return statusSelector;
    }

   private String statusColor(String status) {
    switch (status) {
        case Book.CURRENTLY_READING:
            return "#B9878A";
        case Book.WANT_TO_READ:
            return "#D8A6A8";
        case Book.COMPLETED:
            return "#743F50";
        case Book.ON_HOLD:
            return "#A88B91";
        case Book.ABANDONED:
            return "#8C7777";
        default:
            throw new IllegalArgumentException("Unsupported book status: " + status);
    }
}

    private void updateBookStatus(Book book, String status) {
        bookManager.updateStatus(book, status);
        saveBooks();
        refreshBookList(searchField.getText());
    }

    private Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
