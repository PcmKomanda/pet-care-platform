package app.controller.petowner.forms;

import app.model.Company;
import app.model.Reservation;
import app.model.Review;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ReviewRepository;
import app.repository.UserRepository;
import app.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.time.format.DateTimeFormatter;

public class ReviewFormController {

    private static final String COMPANY_TARGET = "Company";
    private static final String CARETAKER_TARGET = "Caretaker";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<String> targetField;
    @FXML private ComboBox<Integer> ratingField;
    @FXML private TextArea commentField;

    private final ReviewRepository reviewRepository = new ReviewRepository();
    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();

    private Reservation reservation;
    private Review existingReview;

    @FXML public void initialize() {
        for (int rating = 1; rating <= 5; rating++) {
            ratingField.getItems().add(rating);
        }
        ratingField.getSelectionModel().selectLast();
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;

        Company company = reservation.getServiceTimeSlot().getService().getCompany();
        User caretaker = reservation.getCaretaker();

        formTitleLabel.setText("Review \"" + reservation.getServiceTimeSlot().getService().getName()
                + "\" (" + DATE_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()) + ")");
        targetField.getItems().add(COMPANY_TARGET + ": " + company.getName());
        if (caretaker != null) {
            targetField.getItems().add(CARETAKER_TARGET + ": " + caretaker.getFullName());
        }
        targetField.getSelectionModel().selectFirst();
    }

    public void setReview(Review review) {
        this.existingReview = review;

        formTitleLabel.setText("Edit review");
        targetField.getItems().add(targetText(review));
        targetField.getSelectionModel().selectFirst();
        targetField.setDisable(true);
        ratingField.getSelectionModel().select(review.getRating());
        commentField.setText(review.getComment());
    }

    private static String targetText(Review review) {
        if (review.getReviewedCompany() != null) {
            return COMPANY_TARGET + ": " + review.getReviewedCompany().getName();
        }
        User reviewedUser = review.getReviewedUser();
        return reviewedUser == null ? "-" : CARETAKER_TARGET + ": " + reviewedUser.getFullName();
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
            Integer rating = ratingField.getSelectionModel().getSelectedItem();
            String comment = commentField.getText() == null ? "" : commentField.getText().trim();
            if (rating == null) {
                throw new IllegalArgumentException("Select a rating.");
            }
            if (comment.isEmpty()) {
                throw new IllegalArgumentException("Comment cannot be empty.");
            }

            if (existingReview != null) {
                existingReview.updateReview(rating, comment);
                reviewRepository.update(existingReview);

                Alert updated = new Alert(Alert.AlertType.INFORMATION);
                updated.setHeaderText("Review updated");
                updated.setContentText("Your review was updated.");
                updated.showAndWait();
                close(event);
                return;
            }

            boolean reviewCaretaker = targetField.getSelectionModel().getSelectedItem() != null
                    && targetField.getSelectionModel().getSelectedItem().startsWith(CARETAKER_TARGET);

            User author = userRepository.findByIdWithWrittenReviews(
                    Session.getCurrentUser().getId());
            User reviewedUser = null;
            Company reviewedCompany = null;
            if (reviewCaretaker) {
                reviewedUser = userRepository.findByIdWithReceivedReviews(
                        reservation.getCaretaker().getId());
            } else {
                reviewedCompany = companyRepository.findByIdWithReviews(
                        reservation.getServiceTimeSlot().getService().getCompany().getId());
            }

            Review review = new Review(rating, comment, true, author, reservation,
                    reviewedUser, reviewedCompany);
            reviewRepository.save(review);

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setHeaderText("Review submitted");
            info.setContentText("Thank you! Your review was saved.");
            info.showAndWait();
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Review was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
