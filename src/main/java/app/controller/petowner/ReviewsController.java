package app.controller.petowner;

import app.controller.petowner.forms.ReviewFormController;
import app.model.Review;
import app.model.User;
import app.repository.ReviewRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReviewsController {

    private static final String ALL = "All";
    private static final String CARD_STYLE =
            "-fx-background-color: white; -fx-background-radius: 6; "
                    + "-fx-border-color: #dddddd; -fx-border-radius: 6; -fx-padding: 12;";
    private static final String DETAIL_STYLE = "-fx-font-size: 12px; -fx-text-fill: #555555;";
    private static final String VALUE_STYLE = "-fx-font-size: 12px; -fx-font-weight: bold;";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TextField searchField;
    @FXML private ComboBox<String> ratingFilter;
    @FXML private VBox cardsBox;

    private final ReviewRepository reviewRepository = new ReviewRepository();
    private List<Review> reviews = List.of();

    @FXML public void initialize() {
        setupFilters();
        reloadReviews();
    }

    private void reloadReviews() {
        User user = Session.getCurrentUser();
        if (user != null) {
            reviews = reviewRepository.findByAuthorWithDetails(user);
        }
        updateCards();
    }

    private void setupFilters() {
        ratingFilter.getItems().add(ALL);
        for (int rating = 1; rating <= 5; rating++) {
            ratingFilter.getItems().add(String.valueOf(rating));
        }
        ratingFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateCards());
        ratingFilter.valueProperty().addListener((obs, old, value) -> updateCards());
    }

    private void updateCards() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String rating = ALL.equals(ratingFilter.getValue()) ? null : ratingFilter.getValue();

        cardsBox.getChildren().clear();
        boolean any = false;
        for (Review review : reviews) {
            if (!matches(review, query, rating)) {
                continue;
            }
            any = true;
            cardsBox.getChildren().add(createCard(review));
        }
        if (!any) {
            Label empty = new Label("No reviews match your search.");
            empty.setStyle("-fx-font-size: 14px; -fx-text-fill: #888888;");
            cardsBox.getChildren().add(empty);
        }
    }

    private static boolean matches(Review review, String query, String rating) {
        boolean matchesQuery = query.isEmpty() || searchText(review).contains(query);
        boolean matchesRating = rating == null
                || String.valueOf(review.getRating()).equals(rating);
        return matchesQuery && matchesRating;
    }

    private static String searchText(Review review) {
        return String.join(" ",
                targetText(review),
                review.getReservation().getServiceTimeSlot().getService().getName(),
                String.valueOf(review.getRating()),
                review.getComment(),
                DATE_TIME_FORMAT.format(review.getCreatedAt())
        ).toLowerCase();
    }

    private VBox createCard(Review review) {
        Label serviceLabel = new Label(
                review.getReservation().getServiceTimeSlot().getService().getName());
        serviceLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label targetLabel = new Label("Review of " + targetText(review));
        targetLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #777777;");

        Label commentLabel = new Label(review.getComment());
        commentLabel.setWrapText(true);
        commentLabel.setStyle("-fx-font-size: 13px;");
        commentLabel.setMaxWidth(520);

        VBox left = new VBox(4.0, serviceLabel, targetLabel, commentLabel);
        left.setAlignment(Pos.TOP_LEFT);

        VBox right = new VBox(4.0,
                detailRow("Rating", review.getRating() + "/5"),
                detailRow("Date", DATE_TIME_FORMAT.format(
                        review.getReservation().getServiceTimeSlot().getStartDateTime())),
                detailRow("Written", DATE_TIME_FORMAT.format(review.getCreatedAt())));
        right.setAlignment(Pos.TOP_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox content = new HBox(16.0, left, spacer, right);

        Button editButton = new Button("Edit");
        editButton.setOnAction(event -> openEditForm(review));
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(event -> deleteReview(review));
        HBox bottom = new HBox(8.0);
        bottom.setAlignment(Pos.BOTTOM_RIGHT);
        bottom.getChildren().addAll(editButton, deleteButton);

        VBox card = new VBox(8.0, content, bottom);
        card.setStyle(CARD_STYLE);
        return card;
    }

    private void openEditForm(Review review) {
        try {
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            ReviewFormController form = SceneManager.switchScene(stage,
                    "pet-owner/forms/review-form.fxml", "Edit review");
            form.setReview(review);
            stage.showAndWait();
            reloadReviews();
        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Review form failed to open");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private void deleteReview(Review review) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete review");
        confirmation.setContentText("Delete your review of " + targetText(review)
                + "? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            reviewRepository.delete(review);
            reloadReviews();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Review was not deleted");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private static String targetText(Review review) {
        if (review.getReviewedCompany() != null) {
            return "Company: " + review.getReviewedCompany().getName();
        }
        User reviewedUser = review.getReviewedUser();
        return reviewedUser == null ? "-" : "Caretaker: " + reviewedUser.getFullName();
    }

    private static HBox detailRow(String label, String value) {
        Label nameLabel = new Label(label + ": ");
        nameLabel.setStyle(DETAIL_STYLE);
        Label valueLabel = new Label(value);
        valueLabel.setStyle(VALUE_STYLE);
        return new HBox(2.0, nameLabel, valueLabel);
    }
}
