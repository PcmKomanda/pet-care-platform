package app.controller.caretaker;

import app.controller.caretaker.forms.ServiceReportFormController;

import app.enums.ReservationStatus;
import app.model.Reservation;
import app.model.User;
import app.repository.ReservationRepository;
import app.repository.ServiceReportRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AssignedReservationsController {

    private static final String ALL = "All";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, Integer> idColumn;
    @FXML private TableColumn<Reservation, String> serviceColumn;
    @FXML private TableColumn<Reservation, String> companyColumn;
    @FXML private TableColumn<Reservation, String> startColumn;
    @FXML private TableColumn<Reservation, String> endColumn;
    @FXML private TableColumn<Reservation, String> petColumn;
    @FXML private TableColumn<Reservation, String> customerColumn;
    @FXML private TableColumn<Reservation, BigDecimal> priceColumn;
    @FXML private TableColumn<Reservation, String> statusColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> updatedAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button startButton;
    @FXML private Button completeButton;
    @FXML private Button reportButton;

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final ServiceReportRepository reportRepository = new ServiceReportRepository();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final FilteredList<Reservation> visibleReservations =
            new FilteredList<>(reservations, reservation -> true);

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        serviceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getServiceTimeSlot().getService().getName()));
        companyColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getServiceTimeSlot().getService().getCompany().getName()));
        startColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_TIME_FORMAT.format(
                        cell.getValue().getServiceTimeSlot().getStartDateTime())));
        endColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_TIME_FORMAT.format(
                        cell.getValue().getServiceTimeSlot().getEndDateTime())));
        petColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPet().getName()));
        customerColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCustomer().getFullName()));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("bookedPrice"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        reservationsTable.setItems(visibleReservations);
        setupFilters();

        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, reservation) ->
                updateActionButtons(reservation));

        reloadReservations();
    }

    private void reloadReservations() {
        User user = Session.getCurrentUser();
        if (user != null) {
            reservations.setAll(reservationRepository.findByCaretakerWithDetails(user));
        }
    }

    private void updateActionButtons(Reservation reservation) {
        ReservationStatus status = reservation == null ? null : reservation.getStatus();
        startButton.setDisable(status != ReservationStatus.PENDING
                && status != ReservationStatus.CONFIRMED);
        completeButton.setDisable(status != ReservationStatus.IN_PROGRESS);
        reportButton.setDisable(status != ReservationStatus.IN_PROGRESS
                && status != ReservationStatus.COMPLETED);
    }

    @FXML protected void onStartClick() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        applyChange(selected, selected::start);
    }

    @FXML protected void onCompleteClick() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        applyChange(selected, selected::complete);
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

    @FXML protected void onReportClick() throws IOException {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ServiceReportFormController form = SceneManager.switchScene(stage,
                "caretaker/forms/service-report.fxml", "Service report");
        form.setReservation(selected);
        form.setExistingReport(reportRepository.findByReservationId(selected.getId()));
        form.setOnSaved(this::reloadReservations);
        stage.showAndWait();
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
        String status = ALL.equals(statusFilter.getValue()) ? null : statusFilter.getValue();
        visibleReservations.setPredicate(reservation ->
                (query.isEmpty() || searchText(reservation).contains(query))
                        && (status == null || reservation.getStatus().toString().equals(status)));
    }

    private static String searchText(Reservation reservation) {
        return String.join(" ",
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getService().getCompany().getName(),
                DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()),
                DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getEndDateTime()),
                reservation.getPet().getName(),
                reservation.getCustomer().getFullName(),
                reservation.getBookedPrice().toPlainString(),
                reservation.getStatus().toString()
        ).toLowerCase();
    }
}
