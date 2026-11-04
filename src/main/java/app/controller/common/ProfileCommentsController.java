package app.controller.common;

import app.enums.UserRole;
import app.model.Comment;
import app.model.Company;
import app.model.User;
import app.repository.CommentRepository;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileCommentsController {

    private static final String CARD_STYLE =
            "-fx-background-color: white; -fx-background-radius: 6; "
                    + "-fx-border-color: #dddddd; -fx-border-radius: 6; -fx-padding: 10;";
    private static final String REPLY_STYLE =
            "-fx-background-color: #f7f7f7; -fx-background-radius: 6; "
                    + "-fx-border-color: #eeeeee; -fx-border-radius: 6; -fx-padding: 8;";
    private static final String META_STYLE = "-fx-font-size: 11px; -fx-text-fill: #777777;";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label titleLabel;
    @FXML private VBox commentsBox;
    @FXML private TextArea newCommentArea;

    private final CommentRepository commentRepository = new CommentRepository();
    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();

    private Company company;
    private User profileOwner;
    private List<Comment> comments = List.of();

    public void setCompany(Company company) {
        this.company = company;
        titleLabel.setText("Comments - company \"" + company.getName() + "\"");
        reloadComments();
    }

    public void setProfileOwner(User profileOwner) {
        this.profileOwner = profileOwner;
        titleLabel.setText("Comments - " + profileOwner.getFullName());
        reloadComments();
    }

    private void reloadComments() {
        if (company != null) {
            comments = commentRepository.findByCompanyWithDetails(company);
        } else if (profileOwner != null) {
            comments = commentRepository.findByProfileOwnerWithDetails(profileOwner);
        } else {
            comments = List.of();
        }
        updateComments();
    }

    private void updateComments() {
        commentsBox.getChildren().clear();

        List<Comment> topLevel = comments.stream()
                .filter(comment -> comment.getParentComment() == null)
                .toList();
        Map<Integer, List<Comment>> repliesByParent = new HashMap<>();
        for (Comment comment : comments) {
            Comment parent = comment.getParentComment();
            if (parent != null) {
                repliesByParent.computeIfAbsent(parent.getId(), id -> new ArrayList<>())
                        .add(comment);
            }
        }

        if (topLevel.isEmpty()) {
            Label empty = new Label("No comments yet.");
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #888888;");
            commentsBox.getChildren().add(empty);
            return;
        }
        for (Comment comment : topLevel) {
            VBox card = createCard(comment, CARD_STYLE);
            addReplies(comment, card, repliesByParent);
            commentsBox.getChildren().add(card);
        }
    }

    private void addReplies(Comment parent, VBox parentCard, Map<Integer, List<Comment>> repliesByParent) {
        for (Comment reply : repliesByParent.getOrDefault(parent.getId(), List.of())) {
            VBox card = createCard(reply, REPLY_STYLE);
            addReplies(reply, card, repliesByParent);
            parentCard.getChildren().add(card);
        }
    }

    private VBox createCard(Comment comment, String style) {
        Label authorLabel = new Label(comment.getAuthor().getFullName()
                + (comment.isDeleted() ? "" : "  \u00b7  " + comment.getCreatedAt().format(DATE_TIME_FORMAT)));
        authorLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Label contentLabel = new Label(comment.isDeleted()
                ? "(deleted)" : comment.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 13px;");
        contentLabel.setMaxWidth(440);

        VBox card = new VBox(4.0, authorLabel, contentLabel);

        User current = Session.getCurrentUser();
        boolean ownComment = current != null && current.getId() == comment.getAuthor().getId();
        boolean admin = current != null && current.getRole() == UserRole.ADMIN;
        if (!comment.isDeleted()) {
            HBox actions = new HBox(8.0);
            actions.setAlignment(Pos.CENTER_LEFT);
            if (ownComment) {
                Button editButton = new Button("Edit");
                editButton.setOnAction(event -> startEdit(comment, contentLabel));
                actions.getChildren().add(editButton);
            }
            Button replyButton = new Button("Reply");
            replyButton.setOnAction(event -> startReply(comment, card));
            actions.getChildren().add(replyButton);
            if (ownComment || admin) {
                Button deleteButton = new Button("Delete");
                deleteButton.setOnAction(event -> deleteComment(comment));
                actions.getChildren().add(deleteButton);
            }
            card.getChildren().add(actions);
        }
        card.setStyle(style);
        return card;
    }

    private void startEdit(Comment comment, Label contentLabel) {
        TextField editField = new TextField(comment.getContent());
        editField.setMaxWidth(440);
        Button saveButton = new Button("Save");
        saveButton.setOnAction(event -> saveEdit(comment, editField));

        HBox editRow = new HBox(8.0, editField, saveButton);
        editRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = (VBox) contentLabel.getParent();
        int index = card.getChildren().indexOf(contentLabel);
        card.getChildren().set(index, editRow);
    }

    private void saveEdit(Comment comment, TextField editField) {
        try {
            comment.editContent(editField.getText());
            commentRepository.update(comment);
            reloadComments();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void startReply(Comment parent, VBox parentCard) {
        TextField replyField = new TextField();
        replyField.setPromptText("Your reply...");
        replyField.setMaxWidth(440);
        Button sendButton = new Button("Reply");
        sendButton.setOnAction(event -> addComment(replyField.getText(), parent));

        HBox replyRow = new HBox(8.0, replyField, sendButton);
        replyRow.setAlignment(Pos.CENTER_LEFT);
        replyRow.setStyle("-fx-padding: 4 0 0 0;");
        parentCard.getChildren().add(replyRow);
        replyField.requestFocus();
    }

    private void deleteComment(Comment comment) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete comment");
        confirmation.setContentText("Delete this comment? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            comment.delete();
            commentRepository.update(comment);
            reloadComments();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    @FXML protected void onAddCommentClick() {
        addComment(newCommentArea.getText(), null);
    }

    private void addComment(String content, Comment parent) {
        try {
            String text = content == null ? "" : content.trim();
            if (text.isEmpty()) {
                throw new IllegalArgumentException("Comment cannot be empty.");
            }

            User author = userRepository.findByIdWithComments(Session.getCurrentUser().getId());
            Company companyTarget = company == null
                    ? null : companyRepository.findByIdWithProfileComments(company.getId());
            User userTarget = profileOwner == null
                    ? null : userRepository.findByIdWithProfileComments(profileOwner.getId());
            Comment parentComment = parent == null
                    ? null : commentRepository.findByIdWithReplies(parent.getId());

            Comment comment = new Comment(text, author, parentComment, companyTarget, userTarget);
            commentRepository.save(comment);

            newCommentArea.clear();
            reloadComments();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setHeaderText("Comment was not saved");
        error.setContentText(message);
        error.showAndWait();
    }
}
