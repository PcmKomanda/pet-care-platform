package app.controller.petowner;

import app.controller.petowner.forms.ReviewFormController;
import app.model.Review;
import app.model.User;
import app.repository.ReviewRepository;
import app.util.Alerts;
import app.util.CardList;
import app.util.Cards;
import app.util.Converters;
import app.util.SceneManager;
import app.util.Session;
import app.util.TableFilters;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class ReviewsController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> ratingFilter;
    @FXML private VBox cardsBox;

    private final ReviewRepository reviewRepository = new ReviewRepository();
    private CardList<Review> cards;

    @FXML public void initialize() {
        cards = CardList.install(searchField, cardsBox, ReviewsController::searchText,
                        this::createCard, "No reviews match your search.")
                .addFilter(ratingFilter,
                        List.of(TableFilters.ALL, "1", "2", "3", "4", "5"),
                        Integer::valueOf, (review, rating) -> review.getRating() == rating);
        reloadReviews();
    }

    private void reloadReviews() {
        cards.setItems(reviewRepository.findByAuthorWithDetails(Session.requireUser()));
    }

    private static String searchText(Review review) {
        return String.join(" ",
                targetText(review),
                review.getReservation().getServiceTimeSlot().getService().getName(),
                String.valueOf(review.getRating()),
                review.getComment(),
                Converters.DATE_TIME_FORMAT.format(review.getCreatedAt())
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
                Cards.detailRow("Rating", review.getRating() + "/5"),
                Cards.detailRow("Date", Converters.DATE_TIME_FORMAT.format(
                        review.getReservation().getServiceTimeSlot().getStartDateTime())),
                Cards.detailRow("Written", Converters.DATE_TIME_FORMAT.format(review.getCreatedAt())));
        right.setAlignment(Pos.TOP_RIGHT);

        Button editButton = new Button("Edit");
        editButton.setOnAction(event -> openEditForm(review));
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(event -> deleteReview(review));
        HBox bottom = new HBox(8.0);
        bottom.setAlignment(Pos.BOTTOM_RIGHT);
        bottom.getChildren().addAll(editButton, deleteButton);

        return Cards.card(left, right, bottom);
    }

    private void openEditForm(Review review) {
        try {
            SceneManager.showModal("pet-owner/forms/review-form.fxml", "Edit review",
                    (ReviewFormController form) -> form.setReview(review));
            reloadReviews();
        } catch (IOException e) {
            Alerts.error("Review form failed to open", e.getMessage());
        }
    }

    private void deleteReview(Review review) {
        if (!Alerts.confirm("Delete review", "Delete your review of " + targetText(review)
                + "? This cannot be undone.")) {
            return;
        }
        Alerts.guarded("Review was not deleted", () -> {
            reviewRepository.delete(review);
            reloadReviews();
        });
    }

    private static String targetText(Review review) {
        if (review.getReviewedCompany() != null) {
            return "Company: " + review.getReviewedCompany().getName();
        }
        User reviewedUser = review.getReviewedUser();
        return reviewedUser == null ? "-" : "Caretaker: " + reviewedUser.getFullName();
    }
}
