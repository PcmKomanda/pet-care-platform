package app.controller.admin;

import app.enums.ReservationStatus;
import app.model.Reservation;
import app.repository.ReservationRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public class ReservationsController {

    private static final String ALL = "All";

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, Integer> idColumn;
    @FXML private TableColumn<Reservation, String> customerColumn;
    @FXML private TableColumn<Reservation, String> petColumn;
    @FXML private TableColumn<Reservation, String> serviceColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> startsAtColumn;
    @FXML private TableColumn<Reservation, String> caretakerColumn;
    @FXML private TableColumn<Reservation, BigDecimal> priceColumn;
    @FXML private TableColumn<Reservation, String> statusColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button confirmButton;
    @FXML private Button rejectButton;
    @FXML private Button startButton;
    @FXML private Button completeButton;
    @FXML private Button cancelButton;
    @FXML private Button deleteButton;

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final FilteredList<Reservation> visibleReservations =
            new FilteredList<>(reservations, reservation -> true);

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        customerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCustomer() == null ? "" : cell.getValue().getCustomer().getFullName()));
        petColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPet() == null ? "" : cell.getValue().getPet().getName()));
        serviceColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getServiceTimeSlot().getService().getName()));
        startsAtColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(
                cell.getValue().getServiceTimeSlot().getStartDateTime()));
        caretakerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCaretaker() == null ? "" : cell.getValue().getCaretaker().getFullName()));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("bookedPrice"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));

        reservationsTable.setItems(visibleReservations);
        setupFilters();

        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, reservation) ->
                updateActionButtons(reservation));

        reloadReservations();
    }

    private void reloadReservations() {
        reservations.setAll(reservationRepository.findAllWithDetails());
    }

    private void updateActionButtons(Reservation reservation) {
        ReservationStatus status = reservation == null ? null : reservation.getStatus();
        confirmButton.setDisable(status != ReservationStatus.PENDING);
        rejectButton.setDisable(status != ReservationStatus.PENDING);
        startButton.setDisable(status != ReservationStatus.PENDING
                && status != ReservationStatus.CONFIRMED);
        completeButton.setDisable(status != ReservationStatus.IN_PROGRESS);
        cancelButton.setDisable(status == ReservationStatus.COMPLETED
                || status == ReservationStatus.CANCELLED);
        deleteButton.setDisable(reservation == null);
    }

    @FXML protected void onConfirmClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        applyChange(selected, selected::confirm);
    }

    @FXML protected void onRejectClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        String reason = askReason("Reject reservation", "Enter the rejection reason:");
        if (reason == null) return;
        applyChange(selected, () -> selected.reject(reason));
    }

    @FXML protected void onStartClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        applyChange(selected, selected::start);
    }

    @FXML protected void onCompleteClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        applyChange(selected, selected::complete);
    }

    @FXML protected void onCancelClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        String reason = askReason("Cancel reservation", "Enter the cancellation reason:");
        if (reason == null) return;
        applyChange(selected, () -> selected.cancel(reason));
    }

    @FXML protected void onDeleteClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete reservation");
        confirmation.setContentText("Delete reservation #" + selected.getId()
                + " of " + selected.getCustomer().getFullName() + "? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            reservationRepository.delete(selected);
            reloadReservations();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Reservation was not deleted");
            error.setContentText("The reservation still has linked records (reviews, messages "
                    + "or a service report) that must be removed first.");
            error.showAndWait();
        }
    }

    private Reservation selectedReservation() {
        return reservationsTable.getSelectionModel().getSelectedItem();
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

    private void applyChange(Reservation reservation, Runnable change) {
        try {
            change.run();
            reservationRepository.update(reservation);
            reloadReservations();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Reservation was not updated");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private void setupFilters() {
        statusFilter.getItems().add(ALL);
        for (ReservationStatus status : ReservationStatus.values()) {
            statusFilter.getItems().add(status.toString());
        }
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = statusFilter.getValue();
        ReservationStatus statusValue = ALL.equals(status) ? null : ReservationStatus.valueOf(status);
        visibleReservations.setPredicate(reservation ->
                (query.isEmpty() || searchText(reservation).contains(query))
                        && (statusValue == null || reservation.getStatus() == statusValue));
    }

    private static String searchText(Reservation reservation) {
        return String.join(" ",
                reservation.getCustomer().getFullName(),
                reservation.getPet().getName(),
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getStartDateTime().toString(),
                reservation.getCaretaker() == null ? "" : reservation.getCaretaker().getFullName(),
                reservation.getBookedPrice().toString(),
                reservation.getStatus().toString()).toLowerCase();
    }
}
