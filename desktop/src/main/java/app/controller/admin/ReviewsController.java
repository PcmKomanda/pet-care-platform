package app.controller.admin;

import app.model.Review;
import app.repository.ReviewRepository;
import app.util.TableEditing;
import app.util.TableFilters;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReviewsController {

    @FXML private TableView<Review> reviewsTable;
    @FXML private TableColumn<Review, Integer> idColumn;
    @FXML private TableColumn<Review, Integer> ratingColumn;
    @FXML private TableColumn<Review, String> authorColumn;
    @FXML private TableColumn<Review, String> targetColumn;
    @FXML private TableColumn<Review, String> commentColumn;
    @FXML private TableColumn<Review, Boolean> activeColumn;
    @FXML private TableColumn<Review, LocalDateTime> createdAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> ratingFilter;
    @FXML private ComboBox<String> activeFilter;

    private final ReviewRepository reviewRepository = new ReviewRepository();
    private final ObservableList<Review> reviews = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        authorColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAuthor().getFullName()));
        targetColumn.setCellValueFactory(cell -> new SimpleStringProperty(targetText(cell.getValue())));
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("isActive"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        reviewsTable.setEditable(true);
        TableEditing.editableComboBox(ratingColumn, reviewRepository,
                (review, rating) -> review.updateReview(rating, review.getComment()),
                1, 2, 3, 4, 5);
        TableEditing.editableText(commentColumn, reviewRepository,
                (review, comment) -> review.updateReview(review.getRating(), comment));
        TableEditing.editableComboBox(activeColumn, reviewRepository,
                (review, active) -> {
                    if (active) {
                        review.activate();
                    } else {
                        review.deactivate();
                    }
                }, true, false);

        List<String> ratingOptions = new ArrayList<>();
        ratingOptions.add(TableFilters.ALL);
        for (int rating = 1; rating <= 5; rating++) {
            ratingOptions.add(String.valueOf(rating));
        }
        TableFilters.install(searchField, reviewsTable, reviews, ReviewsController::searchText)
                .addFilter(ratingFilter, ratingOptions, Integer::valueOf,
                        (review, rating) -> review.getRating() == rating)
                .addBooleanFilter(activeFilter,
                        (review, active) -> review.getIsActive().equals(active));

        reloadReviews();
    }

    private static String targetText(Review review) {
        return review.getReviewedUser() != null
                ? "User: " + review.getReviewedUser().getFullName()
                : "Company: " + review.getReviewedCompany().getName();
    }

    private void reloadReviews() {
        reviews.setAll(reviewRepository.findAllWithDetails());
    }

    private static String searchText(Review review) {
        return String.join(" ",
                String.valueOf(review.getRating()),
                review.getAuthor().getFullName(),
                review.getReviewedUser() != null
                        ? review.getReviewedUser().getFullName()
                        : review.getReviewedCompany().getName(),
                review.getComment(),
                String.valueOf(review.getIsActive()));
    }
}
