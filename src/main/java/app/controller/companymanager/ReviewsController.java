package app.controller.companymanager;

import app.model.Company;
import app.model.Review;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ReviewRepository;
import app.util.Session;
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
import java.time.format.DateTimeFormatter;

public class ReviewsController {

    private static final String ALL = "All";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TableView<Review> reviewsTable;
    @FXML private TableColumn<Review, Integer> idColumn;
    @FXML private TableColumn<Review, String> authorColumn;
    @FXML private TableColumn<Review, Integer> ratingColumn;
    @FXML private TableColumn<Review, String> targetColumn;
    @FXML private TableColumn<Review, String> reservationColumn;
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
        authorColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAuthor().getFullName()));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        targetColumn.setCellValueFactory(cell -> {
            Review review = cell.getValue();
            User reviewedUser = review.getReviewedUser();
            String target = reviewedUser != null
                    ? "Employee: " + reviewedUser.getFullName()
                    : "Company: " + review.getReviewedCompany().getName();
            return new SimpleStringProperty(target);
        });
        reservationColumn.setCellValueFactory(cell -> {
            Review review = cell.getValue();
            return new SimpleStringProperty(
                    review.getReservation().getServiceTimeSlot().getService().getName()
                            + " (" + DATE_TIME_FORMAT.format(
                            review.getReservation().getServiceTimeSlot().getStartDateTime())
                            + ")");
        });
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("isActive"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        reviewsTable.setItems(visibleReviews);
        setupFilters();

        User user = Session.getCurrentUser();
        if (user != null) {
            Company company = new CompanyRepository().findByManager(user);
            if (company != null) {
                reviews.setAll(reviewRepository.findByCompanyWithDetails(company));
            }
        }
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

    private static String searchText(Review review) {
        return String.join(" ",
                String.valueOf(review.getRating()),
                review.getAuthor().getFullName(),
                review.getReviewedUser() != null
                        ? review.getReviewedUser().getFullName()
                        : review.getReviewedCompany().getName(),
                review.getReservation().getServiceTimeSlot().getService().getName(),
                review.getComment(),
                String.valueOf(review.getIsActive())).toLowerCase();
    }
}
