package app.controller.caretaker;

import app.controller.caretaker.forms.ServiceReportFormController;
import app.controller.common.AbstractReservationsController;
import app.enums.ReservationStatus;
import app.model.Reservation;
import app.repository.ServiceReportRepository;
import app.util.Converters;
import app.util.SceneManager;
import app.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDateTime;

public class AssignedReservationsController extends AbstractReservationsController {

    @FXML private TableColumn<Reservation, String> companyColumn;
    @FXML private TableColumn<Reservation, String> startColumn;
    @FXML private TableColumn<Reservation, String> endColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> updatedAtColumn;
    @FXML private Button startButton;
    @FXML private Button completeButton;
    @FXML private Button reportButton;

    private final ServiceReportRepository reportRepository = new ServiceReportRepository();

    @FXML public void initialize() {
        setupCommonColumns();
        companyColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getServiceTimeSlot().getService().getCompany().getName()));
        startColumn.setCellValueFactory(cell -> new SimpleStringProperty(Converters.DATE_TIME_FORMAT.format(
                cell.getValue().getServiceTimeSlot().getStartDateTime())));
        endColumn.setCellValueFactory(cell -> new SimpleStringProperty(Converters.DATE_TIME_FORMAT.format(
                cell.getValue().getServiceTimeSlot().getEndDateTime())));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        installFilters();
        listenSelection();
        reloadReservations();
    }

    @Override
    protected void updateActionButtons(Reservation reservation) {
        ReservationStatus status = reservation == null ? null : reservation.getStatus();
        startButton.setDisable(status != ReservationStatus.PENDING
                && status != ReservationStatus.CONFIRMED);
        completeButton.setDisable(status != ReservationStatus.IN_PROGRESS);
        reportButton.setDisable(status != ReservationStatus.IN_PROGRESS
                && status != ReservationStatus.COMPLETED);
    }

    @FXML protected void onReportClick() throws IOException {
        Reservation selected = selectedReservation();
        if (selected == null) return;

        SceneManager.showModal("caretaker/forms/service-report.fxml", "Service report",
                (ServiceReportFormController form) -> {
                    form.setReservation(selected);
                    form.setExistingReport(reportRepository.findByReservationId(selected.getId()));
                    form.setOnSaved(this::reloadReservations);
                });
    }

    @Override
    protected void reloadReservations() {
        reservations.setAll(reservationRepository.findByCaretakerWithDetails(Session.requireUser()));
    }

    @Override
    protected String searchText(Reservation reservation) {
        return String.join(" ",
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getService().getCompany().getName(),
                Converters.DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()),
                Converters.DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getEndDateTime()),
                reservation.getPet().getName(),
                reservation.getCustomer().getFullName(),
                reservation.getBookedPrice().toPlainString(),
                reservation.getStatus().toString()
        );
    }
}
