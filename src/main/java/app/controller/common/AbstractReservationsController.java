package app.controller.common;

import app.enums.ReservationStatus;
import app.model.Reservation;
import app.repository.ReservationRepository;
import app.util.Alerts;
import app.util.TableFilters;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;

public abstract class AbstractReservationsController {

    @FXML protected TableView<Reservation> reservationsTable;
    @FXML protected TableColumn<Reservation, Integer> idColumn;
    @FXML protected TableColumn<Reservation, String> serviceColumn;
    @FXML protected TableColumn<Reservation, String> petColumn;
    @FXML protected TableColumn<Reservation, String> customerColumn;
    @FXML protected TableColumn<Reservation, BigDecimal> priceColumn;
    @FXML protected TableColumn<Reservation, String> statusColumn;
    @FXML protected TextField searchField;
    @FXML protected ComboBox<String> statusFilter;
    @FXML protected Button confirmButton;
    @FXML protected Button rejectButton;
    @FXML protected Button startButton;
    @FXML protected Button completeButton;
    @FXML protected Button cancelButton;

    protected final ReservationRepository reservationRepository = new ReservationRepository();
    protected final ObservableList<Reservation> reservations = FXCollections.observableArrayList();

    protected void setupCommonColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        serviceColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getServiceTimeSlot().getService().getName()));
        petColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPet().getName()));
        customerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCustomer().getFullName()));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("bookedPrice"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));
    }

    protected void setupCaretakerColumn(TableColumn<Reservation, String> caretakerColumn) {
        caretakerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCaretaker() == null ? "" : cell.getValue().getCaretaker().getFullName()));
    }

    protected TableFilters<Reservation> installFilters() {
        return TableFilters.install(searchField, reservationsTable, reservations, this::searchText)
                .addEnumFilter(statusFilter, ReservationStatus.class,
                        (reservation, status) -> reservation.getStatus() == status);
    }

    protected void listenSelection() {
        reservationsTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, reservation) -> updateActionButtons(reservation));
    }

    protected void updateActionButtons(Reservation reservation) {
        ReservationStatus status = reservation == null ? null : reservation.getStatus();
        if (confirmButton != null) {
            confirmButton.setDisable(status != ReservationStatus.PENDING);
        }
        if (rejectButton != null) {
            rejectButton.setDisable(status != ReservationStatus.PENDING);
        }
        startButton.setDisable(status != ReservationStatus.PENDING
                && status != ReservationStatus.CONFIRMED);
        completeButton.setDisable(status != ReservationStatus.IN_PROGRESS);
        if (cancelButton != null) {
            cancelButton.setDisable(status == ReservationStatus.COMPLETED
                    || status == ReservationStatus.CANCELLED);
        }
    }

    @FXML protected void onConfirmClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        applyChange(selected, selected::confirm);
    }

    @FXML protected void onRejectClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;
        String reason = Alerts.promptRequired("Reject reservation", "Enter the rejection reason:",
                "The reason cannot be empty.");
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
        String reason = Alerts.promptRequired("Cancel reservation", "Enter the cancellation reason:",
                "The reason cannot be empty.");
        if (reason == null) return;
        applyChange(selected, () -> selected.cancel(reason));
    }

    protected Reservation selectedReservation() {
        return reservationsTable.getSelectionModel().getSelectedItem();
    }

    protected void applyChange(Reservation reservation, Runnable change) {
        Alerts.guarded("Reservation was not updated", () -> {
            change.run();
            reservationRepository.update(reservation);
            reloadReservations();
        });
    }

    protected abstract void reloadReservations();

    protected abstract String searchText(Reservation reservation);
}
