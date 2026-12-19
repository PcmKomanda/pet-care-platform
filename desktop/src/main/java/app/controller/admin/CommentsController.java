package app.controller.admin;

import app.model.Comment;
import app.repository.CommentRepository;
import app.util.Alerts;
import app.util.TableEditing;
import app.util.TableFilters;
import app.util.Tables;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;

public class CommentsController {

    @FXML private TableView<Comment> commentsTable;
    @FXML private TableColumn<Comment, Integer> idColumn;
    @FXML private TableColumn<Comment, String> authorColumn;
    @FXML private TableColumn<Comment, String> targetColumn;
    @FXML private TableColumn<Comment, String> contentColumn;
    @FXML private TableColumn<Comment, Boolean> deletedColumn;
    @FXML private TableColumn<Comment, LocalDateTime> createdAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> deletedFilter;
    @FXML private Button deleteButton;

    private final CommentRepository commentRepository = new CommentRepository();
    private final ObservableList<Comment> comments = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        authorColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAuthor().getFullName()));
        targetColumn.setCellValueFactory(cell -> new SimpleStringProperty(targetText(cell.getValue())));
        contentColumn.setCellValueFactory(new PropertyValueFactory<>("content"));
        deletedColumn.setCellValueFactory(new PropertyValueFactory<>("deleted"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        commentsTable.setEditable(true);
        TableEditing.editableText(contentColumn, commentRepository, Comment::editContent);

        TableFilters.install(searchField, commentsTable, comments, CommentsController::searchText)
                .addBooleanFilter(deletedFilter,
                        (comment, deleted) -> comment.isDeleted().equals(deleted));

        Tables.bindSelection(commentsTable, deleteButton);

        reloadComments();
    }

    private static String targetText(Comment comment) {
        return comment.getCompany() != null
                ? "Company: " + comment.getCompany().getName()
                : "User: " + comment.getProfileOwner().getFullName();
    }

    private void reloadComments() {
        comments.setAll(commentRepository.findAllWithDetails());
    }

    @FXML protected void onDeleteClick() {
        Comment selected = commentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alerts.guarded("Comment was not deleted", () -> {
            selected.delete();
            commentRepository.update(selected);
        });
        commentsTable.refresh();
    }

    private static String searchText(Comment comment) {
        return String.join(" ",
                comment.getAuthor().getFullName(),
                comment.getCompany() != null
                        ? comment.getCompany().getName()
                        : comment.getProfileOwner().getFullName(),
                comment.getContent(),
                String.valueOf(comment.isDeleted()));
    }
}
