package app.controller.companymanager;

import app.controller.companymanager.forms.CaretakerAssignmentFormController;
import app.enums.ReservationStatus;
import app.model.Company;
import app.model.Reservation;
import app.model.Service;
import app.model.ServiceReport;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ReservationRepository;
import app.repository.ServiceReportRepository;
import app.repository.UserRepository;
import app.util.SceneManager;
import app.util.Session;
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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class ReservationsController {

    private static final String ALL = "All";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, Integer> idColumn;
    @FXML private TableColumn<Reservation, String> serviceColumn;
    @FXML private TableColumn<Reservation, String> startColumn;
    @FXML private TableColumn<Reservation, String> endColumn;
    @FXML private TableColumn<Reservation, String> petColumn;
    @FXML private TableColumn<Reservation, String> customerColumn;
    @FXML private TableColumn<Reservation, String> caretakerColumn;
    @FXML private TableColumn<Reservation, BigDecimal> priceColumn;
    @FXML private TableColumn<Reservation, String> statusColumn;
    @FXML private TableColumn<Reservation, String> cancellationReasonColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> updatedAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> serviceFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button confirmButton;
    @FXML private Button rejectButton;
    @FXML private Button startButton;
    @FXML private Button completeButton;
    @FXML private Button cancelButton;
    @FXML private Button assignCaretakerButton;
    @FXML private Button deleteReportButton;

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final UserRepository userRepository = new UserRepository();
    private final ServiceReportRepository reportRepository = new ServiceReportRepository();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final FilteredList<Reservation> visibleReservations =
            new FilteredList<>(reservations, reservation -> true);

    private Company company;

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        serviceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getServiceTimeSlot().getService().getName()));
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
        caretakerColumn.setCellValueFactory(cell -> {
            User caretaker = cell.getValue().getCaretaker();
            return new SimpleStringProperty(caretaker == null ? "" : caretaker.getFullName());
        });
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("bookedPrice"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));
        cancellationReasonColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCancellationReason() == null
                        ? "" : cell.getValue().getCancellationReason()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        reservationsTable.setItems(visibleReservations);
        setupFilters();

        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, reservation) ->
                updateActionButtons(reservation));

        User user = Session.getCurrentUser();
        company = user == null ? null : companyRepository.findByManager(user);
        if (company != null) {
            for (Service service : company.getServices()) {
                serviceFilter.getItems().add(service.getName());
            }
            reloadReservations();
        }
    }

    private void reloadReservations() {
        if (company != null) {
            reservations.setAll(reservationRepository.findByCompanyWithDetails(company));
        }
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
        assignCaretakerButton.setDisable(status != ReservationStatus.PENDING);
        deleteReportButton.setDisable(reservation == null || reservation.getServiceReport() == null);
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

    @FXML protected void onAssignCaretakerClick() throws IOException {
        Reservation selected = selectedReservation();
        if (selected == null || company == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        CaretakerAssignmentFormController form = SceneManager.switchScene(stage,
                "company-manager/forms/caretaker-assignment.fxml", "Assign caretaker");
        form.setEmployees(userRepository.findByEmployerCompanyWithAssignedReservations(company));
        form.setReservation(reservationRepository.findByIdForCaretakerAssignment(selected.getId()));
        form.setOnSaved(this::reloadReservations);
        stage.showAndWait();
    }

    @FXML protected void onDeleteReportClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;

        ServiceReport report = selected.getServiceReport();
        if (report == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete service report");
        confirmation.setContentText("Delete the service report of reservation #" + selected.getId()
                + "? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            reportRepository.delete(report);
            reloadReservations();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Service report was not deleted");
            error.setContentText(e.getMessage());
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
        serviceFilter.getItems().add(ALL);
        statusFilter.getItems().add(ALL);
        for (ReservationStatus status : ReservationStatus.values()) {
            statusFilter.getItems().add(status.toString());
        }
        serviceFilter.getSelectionModel().selectFirst();
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        serviceFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String service = ALL.equals(serviceFilter.getValue()) ? null : serviceFilter.getValue();
        String status = ALL.equals(statusFilter.getValue()) ? null : statusFilter.getValue();
        visibleReservations.setPredicate(reservation ->
                (query.isEmpty() || searchText(reservation).contains(query))
                        && (service == null
                        || reservation.getServiceTimeSlot().getService().getName().equals(service))
                        && (status == null || reservation.getStatus().toString().equals(status)));
    }

    private static String searchText(Reservation reservation) {
        User caretaker = reservation.getCaretaker();
        return String.join(" ",
                reservation.getServiceTimeSlot().getService().getName(),
                DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()),
                DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getEndDateTime()),
                reservation.getPet().getName(),
                reservation.getCustomer().getFullName(),
                caretaker == null ? "" : caretaker.getFullName(),
                reservation.getBookedPrice().toPlainString(),
                reservation.getStatus().toString(),
                reservation.getCancellationReason() == null ? "" : reservation.getCancellationReason()
        ).toLowerCase();
    }
}
