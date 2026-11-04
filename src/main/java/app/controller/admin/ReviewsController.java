package app.controller.admin;

import app.model.Review;
import app.repository.ReviewRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;

import java.time.LocalDateTime;

public class ReviewsController {

    private static final String ALL = "All";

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
    private final FilteredList<Review> visibleReviews = new FilteredList<>(reviews, review -> true);

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        authorColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAuthor().getFullName()));
        targetColumn.setCellValueFactory(cell -> {
            Review review = cell.getValue();
            String target = review.getReviewedUser() != null
                    ? "User: " + review.getReviewedUser().getFullName()
                    : "Company: " + review.getReviewedCompany().getName();
            return new SimpleStringProperty(target);
        });
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("isActive"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        reviewsTable.setEditable(true);
        makeRatingColumnEditable();
        makeCommentColumnEditable();
        makeActiveColumnEditable();

        reviewsTable.setItems(visibleReviews);
        setupFilters();

        reviews.setAll(reviewRepository.findAllWithDetails());
    }

    private void setupFilters() {
        ratingFilter.getItems().add(ALL);
        for (int rating = 1; rating <= 5; rating++) {
            ratingFilter.getItems().add(String.valueOf(rating));
        }
        ratingFilter.getSelectionModel().selectFirst();

        activeFilter.getItems().addAll(ALL, "true", "false");
        activeFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        ratingFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
        activeFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        Integer rating = ALL.equals(ratingFilter.getValue())
                ? null : Integer.valueOf(ratingFilter.getValue());
        Boolean active = ALL.equals(activeFilter.getValue())
                ? null : Boolean.valueOf(activeFilter.getValue());
        visibleReviews.setPredicate(review ->
                (query.isEmpty() || searchText(review).contains(query))
                        && (rating == null || review.getRating() == rating)
                        && (active == null || review.getIsActive().equals(active)));
    }

    private void makeRatingColumnEditable() {
        Integer[] ratings = {1, 2, 3, 4, 5};
        ratingColumn.setCellFactory(ComboBoxTableCell.forTableColumn(ratings));
        ratingColumn.setOnEditCommit(event -> commitEdit(event.getRowValue(),
                () -> event.getRowValue().updateReview(
                        event.getNewValue(), event.getRowValue().getComment())));
    }

    private void makeCommentColumnEditable() {
        commentColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        commentColumn.setOnEditCommit(event -> commitEdit(event.getRowValue(),
                () -> event.getRowValue().updateReview(
                        event.getRowValue().getRating(), event.getNewValue())));
    }

    private void makeActiveColumnEditable() {
        activeColumn.setCellFactory(ComboBoxTableCell.forTableColumn(true, false));
        activeColumn.setOnEditCommit(event -> commitEdit(event.getRowValue(), () -> {
            if (event.getNewValue()) {
                event.getRowValue().activate();
            } else {
                event.getRowValue().deactivate();
            }
        }));
    }

    private void commitEdit(Review review, Runnable mutation) {
        try {
            mutation.run();
            reviewRepository.update(review);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Change rejected");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
        reviewsTable.refresh();
    }

    private static String searchText(Review review) {
        return String.join(" ",
                String.valueOf(review.getRating()),
                review.getAuthor().getFullName(),
                review.getReviewedUser() != null
                        ? review.getReviewedUser().getFullName()
                        : review.getReviewedCompany().getName(),
                review.getComment(),
                String.valueOf(review.getIsActive())).toLowerCase();
    }
}
