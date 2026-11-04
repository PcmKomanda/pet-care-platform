package app.controller.petowner;

import app.controller.petowner.forms.ReportViewController;
import app.controller.petowner.forms.ReviewFormController;
import app.enums.ReservationStatus;
import app.model.Reservation;
import app.model.User;
import app.repository.ReservationRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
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
import java.util.Optional;

public class MyReservationsController {

    private static final String ALL = "All";
    private static final String CARD_STYLE =
            "-fx-background-color: white; -fx-background-radius: 6; "
                    + "-fx-border-color: #dddddd; -fx-border-radius: 6; -fx-padding: 12;";
    private static final String DETAIL_STYLE = "-fx-font-size: 12px; -fx-text-fill: #555555;";
    private static final String VALUE_STYLE = "-fx-font-size: 12px; -fx-font-weight: bold;";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private VBox cardsBox;

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private List<Reservation> reservations = List.of();

    @FXML public void initialize() {
        setupFilters();
        reloadReservations();
    }

    private void reloadReservations() {
        User user = Session.getCurrentUser();
        if (user != null) {
            reservations = reservationRepository.findByCustomerWithDetails(user);
        }
        updateCards();
    }

    private void setupFilters() {
        statusFilter.getItems().add(ALL);
        for (ReservationStatus status : ReservationStatus.values()) {
            statusFilter.getItems().add(status.toString());
        }
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateCards());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateCards());
    }

    private void updateCards() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = ALL.equals(statusFilter.getValue()) ? null : statusFilter.getValue();

        cardsBox.getChildren().clear();
        boolean any = false;
        for (Reservation reservation : reservations) {
            if (!matches(reservation, query, status)) {
                continue;
            }
            any = true;
            cardsBox.getChildren().add(createCard(reservation));
        }
        if (!any) {
            Label empty = new Label("No reservations match your search.");
            empty.setStyle("-fx-font-size: 14px; -fx-text-fill: #888888;");
            cardsBox.getChildren().add(empty);
        }
    }

    private static boolean matches(Reservation reservation, String query, String status) {
        boolean matchesQuery = query.isEmpty() || searchText(reservation).contains(query);
        boolean matchesStatus = status == null || reservation.getStatus().toString().equals(status);
        return matchesQuery && matchesStatus;
    }

    private static String searchText(Reservation reservation) {
        User caretaker = reservation.getCaretaker();
        return String.join(" ",
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getService().getCompany().getName(),
                DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()),
                DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getEndDateTime()),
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
                detailRow("Start", DATE_TIME_FORMAT.format(
                        reservation.getServiceTimeSlot().getStartDateTime())),
                detailRow("End", DATE_TIME_FORMAT.format(
                        reservation.getServiceTimeSlot().getEndDateTime())),
                detailRow("Caretaker", caretakerText(reservation)),
                detailRow("Price", reservation.getBookedPrice().toPlainString()),
                detailRow("Status", reservation.getStatus().toString()));
        if (reservation.getCancellationReason() != null) {
            right.getChildren().add(detailRow("Reason", reservation.getCancellationReason()));
        }
        right.setAlignment(Pos.TOP_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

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

        VBox card = new VBox(8.0,
                new HBox(16.0, left, spacer, right),
                bottom);
        card.setStyle(CARD_STYLE);
        return card;
    }

    private static boolean canBeCancelled(Reservation reservation) {
        ReservationStatus status = reservation.getStatus();
        return status != ReservationStatus.COMPLETED && status != ReservationStatus.CANCELLED;
    }

    private static boolean canBeReviewed(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            return false;
        }
        User user = Session.getCurrentUser();
        return user != null && reservation.getReviews().stream()
                .noneMatch(review -> review.getAuthor().getId() == user.getId());
    }

    private void openReviewForm(Reservation reservation) {
        try {
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            ReviewFormController form = SceneManager.switchScene(stage,
                    "pet-owner/forms/review-form.fxml", "Leave review");
            form.setReservation(reservation);
            stage.showAndWait();
            reloadReservations();
        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Review form failed to open");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private static String caretakerText(Reservation reservation) {
        User caretaker = reservation.getCaretaker();
        return caretaker == null ? "-" : caretaker.getFullName();
    }

    private void openReport(Reservation reservation) {
        try {
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            ReportViewController view = SceneManager.switchScene(stage,
                    "pet-owner/forms/report-view.fxml", "Service report");
            view.setReport(reservation.getServiceReport());
            stage.showAndWait();
        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Report failed to open");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private void onCancelClick(Reservation reservation) {
        String reason = askReason("Cancel reservation", "Enter the cancellation reason:");
        if (reason == null) return;

        try {
            reservation.cancel(reason);
            reservationRepository.update(reservation);
            reloadReservations();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Reservation was not cancelled");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private String askReason(String header, String content) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText(header);
        dialog.setContentText(content);
        while (true) {
            Optional<String> result = dialog.showAndWait();
            if (result.isEmpty()) {
                return null;
            }
            String reason = result.get().trim();
            if (!reason.isEmpty()) {
                return reason;
            }
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText(header);
            error.setContentText("The reason cannot be empty.");
            error.showAndWait();
        }
    }

    private static HBox detailRow(String label, String value) {
        Label nameLabel = new Label(label + ": ");
        nameLabel.setStyle(DETAIL_STYLE);
        Label valueLabel = new Label(value);
        valueLabel.setStyle(VALUE_STYLE);
        return new HBox(2.0, nameLabel, valueLabel);
    }
}
