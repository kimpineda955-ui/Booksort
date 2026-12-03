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
        root.setStyle("-fx-background-color: #f5f7fa;");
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
        Label title = new Label("BookSort");
        title.setStyle("-fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Your personal reading organizer");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #d5deeb;");

        VBox branding = new VBox(4, title, subtitle);
        branding.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(branding);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 32, 20, 32));
        header.setStyle("-fx-background-color: #172b4d;");
        return header;
    }

    private VBox createSidebar() {
        Label heading = new Label("Reading Status");
        heading.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #24344d;");

        allBooksButton = createStatusButton("All Books", null, "#64748b");
        VBox statuses = new VBox(8,
                allBooksButton,
                createStatusButton(Book.CURRENTLY_READING, Book.CURRENTLY_READING, "#3b82f6"),
                createStatusButton(Book.WANT_TO_READ, Book.WANT_TO_READ, "#f59e0b"),
                createStatusButton(Book.COMPLETED, Book.COMPLETED, "#22a06b"),
                createStatusButton(Book.ON_HOLD, Book.ON_HOLD, "#8b5cf6"),
                createStatusButton(Book.ABANDONED, Book.ABANDONED, "#ef6461"));
        updateStatusButtonStyles();

        VBox sidebar = new VBox(20, heading, statuses);
        sidebar.setPrefWidth(245);
        sidebar.setMinWidth(210);
        sidebar.setPadding(new Insets(28, 20, 28, 24));
        sidebar.setStyle(
                "-fx-background-color: #ffffff; -fx-border-color: transparent #e4e9f0 transparent transparent;");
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
        String backgroundColor = selected ? "#edf2f8" : "transparent";
        return "-fx-background-color: " + backgroundColor + "; -fx-background-radius: 6px; "
                + "-fx-cursor: hand;";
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
        Label heading = new Label("My Books");
        heading.setStyle(
                "-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #24344d;");

        searchField = new TextField();
        searchField.setPromptText("Search your books...");
        searchField.setPrefWidth(260);
        searchField.setStyle(
                "-fx-background-color: white; -fx-border-color: #d9e0e9; -fx-border-radius: 6px; "
                        + "-fx-background-radius: 6px; -fx-padding: 10px 12px; -fx-font-size: 13px;");
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> refreshBookList(newValue));

        Button addButton = new Button("+ Add");
        addButton.setStyle(
                "-fx-background-color: #22a06b; -fx-text-fill: white; -fx-font-size: 14px; "
                        + "-fx-font-weight: bold; -fx-background-radius: 6px; -fx-padding: 10px 18px; "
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

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        VBox form = new VBox(10,
                new Label("Title"), titleField,
                new Label("Author"), authorField,
                new Label("Reading status"), statusBox,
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
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #24344d;");

        Label author = new Label(book.getAuthor());
        author.setStyle("-fx-font-size: 13px; -fx-text-fill: #758198;");

        VBox details = new VBox(5, title, author);
        HBox row = new HBox(16, details, spacer(), createStatusSelector(book));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 16, 14, 16));
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle(
                "-fx-background-color: #ffffff; -fx-border-color: #e4e9f0; -fx-border-radius: 7px; "
                        + "-fx-background-radius: 7px;");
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
                return "#3b82f6";
            case Book.WANT_TO_READ:
                return "#f59e0b";
            case Book.COMPLETED:
                return "#22a06b";
            case Book.ON_HOLD:
                return "#8b5cf6";
            case Book.ABANDONED:
                return "#ef6461";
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
