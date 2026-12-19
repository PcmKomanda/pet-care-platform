package app.controller.petowner;

import app.controller.petowner.forms.ReportViewController;
import app.controller.petowner.forms.ReviewFormController;
import app.enums.ReservationStatus;
import app.model.Reservation;
import app.model.User;
import app.repository.ReservationRepository;
import app.util.Alerts;
import app.util.CardList;
import app.util.Cards;
import app.util.Converters;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class MyReservationsController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private VBox cardsBox;

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private CardList<Reservation> cards;

    @FXML public void initialize() {
        cards = CardList.install(searchField, cardsBox, MyReservationsController::searchText,
                        this::createCard, "No reservations match your search.")
                .addEnumFilter(statusFilter, ReservationStatus.class,
                        (reservation, status) -> reservation.getStatus() == status);
        reloadReservations();
    }

    private void reloadReservations() {
        cards.setItems(reservationRepository.findByCustomerWithDetails(Session.requireUser()));
    }

    private static String searchText(Reservation reservation) {
        User caretaker = reservation.getCaretaker();
        return String.join(" ",
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getService().getCompany().getName(),
                Converters.DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()),
                Converters.DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getEndDateTime()),
                reservation.getPet().getName(),
                caretaker == null ? "" : caretaker.getFullName(),
                reservation.getBookedPrice().toPlainString(),
                reservation.getStatus().toString(),
                reservation.getCancellationReason() == null ? "" : reservation.getCancellationReason()
        ).toLowerCase();
    }

    private VBox createCard(Reservation reservation) {
        Label serviceLabel = new Label(reservation.getServiceTimeSlot().getService().getName());
        serviceLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label companyLabel = new Label("by "
                + reservation.getServiceTimeSlot().getService().getCompany().getName());
        companyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #777777;");

        Label petLabel = new Label("Pet: " + reservation.getPet().getName());
        petLabel.setStyle("-fx-font-size: 13px;");

        VBox left = new VBox(4.0, serviceLabel, companyLabel, petLabel);
        left.setAlignment(Pos.TOP_LEFT);

        VBox right = new VBox(4.0,
                Cards.detailRow("Start", Converters.DATE_TIME_FORMAT.format(
                        reservation.getServiceTimeSlot().getStartDateTime())),
                Cards.detailRow("End", Converters.DATE_TIME_FORMAT.format(
                        reservation.getServiceTimeSlot().getEndDateTime())),
                Cards.detailRow("Caretaker", caretakerText(reservation)),
                Cards.detailRow("Price", reservation.getBookedPrice().toPlainString()),
                Cards.detailRow("Status", reservation.getStatus().toString()));
        if (reservation.getCancellationReason() != null) {
            right.getChildren().add(Cards.detailRow("Reason", reservation.getCancellationReason()));
        }
        right.setAlignment(Pos.TOP_RIGHT);

        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);
        HBox bottom = new HBox(8.0, buttonSpacer);
        if (canBeCancelled(reservation)) {
            Button cancelButton = new Button("Cancel");
            cancelButton.setOnAction(event -> onCancelClick(reservation));
            bottom.getChildren().add(cancelButton);
        }
        if (reservation.getServiceReport() != null) {
            Button reportButton = new Button("Report");
            reportButton.setOnAction(event -> openReport(reservation));
            bottom.getChildren().add(reportButton);
        }
        if (canBeReviewed(reservation)) {
            Button reviewButton = new Button("Review");
            reviewButton.setOnAction(event -> openReviewForm(reservation));
            bottom.getChildren().add(reviewButton);
        }

        return Cards.card(left, right, bottom);
    }

    private static boolean canBeCancelled(Reservation reservation) {
        ReservationStatus status = reservation.getStatus();
        return status != ReservationStatus.COMPLETED && status != ReservationStatus.CANCELLED;
    }

    private static boolean canBeReviewed(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            return false;
        }
        User user = Session.requireUser();
        return reservation.getReviews().stream()
                .noneMatch(review -> review.getAuthor().getId() == user.getId());
    }

    private void openReviewForm(Reservation reservation) {
        try {
            SceneManager.showModal("pet-owner/forms/review-form.fxml", "Leave review",
                    (ReviewFormController form) -> form.setReservation(reservation));
            reloadReservations();
        } catch (IOException e) {
            Alerts.error("Review form failed to open", e.getMessage());
        }
    }

    private static String caretakerText(Reservation reservation) {
        User caretaker = reservation.getCaretaker();
        return caretaker == null ? "-" : caretaker.getFullName();
    }

    private void openReport(Reservation reservation) {
        try {
            SceneManager.showModal("pet-owner/forms/report-view.fxml", "Service report",
                    (ReportViewController view) -> view.setReport(reservation.getServiceReport()));
        } catch (IOException e) {
            Alerts.error("Report failed to open", e.getMessage());
        }
    }

    private void onCancelClick(Reservation reservation) {
        String reason = Alerts.promptRequired("Cancel reservation", "Enter the cancellation reason:",
                "The reason cannot be empty.");
        if (reason == null) {
            return;
        }
        Alerts.guarded("Reservation was not cancelled", () -> {
            reservation.cancel(reason);
            reservationRepository.update(reservation);
            reloadReservations();
        });
    }
}
