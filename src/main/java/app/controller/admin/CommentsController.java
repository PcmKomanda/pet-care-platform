package app.controller.admin;

import app.model.Comment;
import app.repository.CommentRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;

public class CommentsController {

    private static final String ALL = "All";

    @FXML private TableView<Comment> commentsTable;
    @FXML private TableColumn<Comment, Integer> idColumn;
    @FXML private TableColumn<Comment, String> authorColumn;
    @FXML private TableColumn<Comment, String> targetColumn;
    @FXML private TableColumn<Comment, String> contentColumn;
    @FXML private TableColumn<Comment, Boolean> deletedColumn;
    @FXML private TableColumn<Comment, LocalDateTime> createdAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> deletedFilter;

    private final CommentRepository commentRepository = new CommentRepository();
    private final ObservableList<Comment> comments = FXCollections.observableArrayList();
    private final FilteredList<Comment> visibleComments = new FilteredList<>(comments, comment -> true);

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        // PropertyValueFactory does not support nested paths like "author.fullName".
        authorColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAuthor().getFullName()));
        targetColumn.setCellValueFactory(cell -> {
            Comment comment = cell.getValue();
            String target = comment.getCompany() != null
                    ? "Company: " + comment.getCompany().getName()
                    : "User: " + comment.getProfileOwner().getFullName();
            return new SimpleStringProperty(target);
        });
        contentColumn.setCellValueFactory(new PropertyValueFactory<>("content"));
        deletedColumn.setCellValueFactory(new PropertyValueFactory<>("deleted"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        commentsTable.setItems(visibleComments);
        setupFilters();

        comments.setAll(commentRepository.findAllWithDetails());
    }

    private void setupFilters() {
        deletedFilter.getItems().addAll(ALL, "true", "false");
        deletedFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        deletedFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        Boolean deleted = ALL.equals(deletedFilter.getValue())
                ? null : Boolean.valueOf(deletedFilter.getValue());
        visibleComments.setPredicate(comment ->
                (query.isEmpty() || searchText(comment).contains(query))
                        && (deleted == null || comment.isDeleted().equals(deleted)));
    }

    private static String searchText(Comment comment) {
        return String.join(" ",
                comment.getAuthor().getFullName(),
                comment.getCompany() != null
                        ? comment.getCompany().getName()
                        : comment.getProfileOwner().getFullName(),
                comment.getContent(),
                String.valueOf(comment.isDeleted())).toLowerCase();
    }
}
