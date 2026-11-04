package app.controller.companymanager;

import app.controller.companymanager.forms.CaretakerAssignmentFormController;
import app.controller.common.AbstractReservationsController;
import app.enums.ReservationStatus;
import app.model.Company;
import app.model.Reservation;
import app.model.Service;
import app.model.ServiceReport;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ServiceReportRepository;
import app.repository.UserRepository;
import app.util.Alerts;
import app.util.Converters;
import app.util.SceneManager;
import app.util.Session;
import app.util.TableFilters;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

public class ReservationsController extends AbstractReservationsController {

    @FXML private TableColumn<Reservation, String> caretakerColumn;
    @FXML private TableColumn<Reservation, String> startColumn;
    @FXML private TableColumn<Reservation, String> endColumn;
    @FXML private TableColumn<Reservation, String> cancellationReasonColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> updatedAtColumn;
    @FXML private ComboBox<String> serviceFilter;
    @FXML private Button assignCaretakerButton;
    @FXML private Button deleteReportButton;

    private final CompanyRepository companyRepository = new CompanyRepository();
    private final UserRepository userRepository = new UserRepository();
    private final ServiceReportRepository reportRepository = new ServiceReportRepository();

    private Company company;

    @FXML public void initialize() {
        setupCommonColumns();
        setupCaretakerColumn(caretakerColumn);
        startColumn.setCellValueFactory(cell -> new SimpleStringProperty(Converters.DATE_TIME_FORMAT.format(
                cell.getValue().getServiceTimeSlot().getStartDateTime())));
        endColumn.setCellValueFactory(cell -> new SimpleStringProperty(Converters.DATE_TIME_FORMAT.format(
                cell.getValue().getServiceTimeSlot().getEndDateTime())));
        cancellationReasonColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCancellationReason() == null
                        ? "" : cell.getValue().getCancellationReason()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        installFilters().addFilter(serviceFilter, List.of(TableFilters.ALL), Function.identity(),
                (reservation, service) ->
                        reservation.getServiceTimeSlot().getService().getName().equals(service));

        listenSelection();

        company = companyRepository.findByManager(Session.requireUser());
        if (company != null) {
            for (Service service : company.getServices()) {
                serviceFilter.getItems().add(service.getName());
            }
            reloadReservations();
        }
    }

    @Override
    protected void updateActionButtons(Reservation reservation) {
        super.updateActionButtons(reservation);
        assignCaretakerButton.setDisable(reservation == null
                || reservation.getStatus() != ReservationStatus.PENDING);
        deleteReportButton.setDisable(reservation == null || reservation.getServiceReport() == null);
    }

    @FXML protected void onAssignCaretakerClick() throws IOException {
        Reservation selected = selectedReservation();
        if (selected == null || company == null) return;

        SceneManager.showModal("company-manager/forms/caretaker-assignment.fxml", "Assign caretaker",
                (CaretakerAssignmentFormController form) -> {
                    form.setEmployees(
                            userRepository.findByEmployerCompanyWithAssignedReservations(company));
                    form.setReservation(
                            reservationRepository.findByIdForCaretakerAssignment(selected.getId()));
                    form.setOnSaved(this::reloadReservations);
                });
    }

    @FXML protected void onDeleteReportClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;

        ServiceReport report = selected.getServiceReport();
        if (report == null) return;

        if (!Alerts.confirm("Delete service report", "Delete the service report of reservation #"
                + selected.getId() + "? This cannot be undone.")) {
            return;
        }

        Alerts.guarded("Service report was not deleted", () -> {
            reportRepository.delete(report);
            reloadReservations();
        });
    }

    @Override
    protected void reloadReservations() {
        if (company != null) {
            reservations.setAll(reservationRepository.findByCompanyWithDetails(company));
        }
    }

    @Override
    protected String searchText(Reservation reservation) {
        User caretaker = reservation.getCaretaker();
        return String.join(" ",
                reservation.getServiceTimeSlot().getService().getName(),
                Converters.DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getStartDateTime()),
                Converters.DATE_TIME_FORMAT.format(reservation.getServiceTimeSlot().getEndDateTime()),
                reservation.getPet().getName(),
                reservation.getCustomer().getFullName(),
                caretaker == null ? "" : caretaker.getFullName(),
                reservation.getBookedPrice().toPlainString(),
                reservation.getStatus().toString(),
                reservation.getCancellationReason() == null ? "" : reservation.getCancellationReason()
        );
    }
}
