package app.controller.companymanager;

import app.controller.companymanager.forms.TimeSlotFormController;
import app.model.Company;
import app.model.Service;
import app.model.ServiceTimeSlot;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ServiceRepository;
import app.repository.ServiceTimeSlotRepository;
import app.util.Alerts;
import app.util.Converters;
import app.util.SceneManager;
import app.util.Session;
import app.util.TableFilters;
import app.util.Tables;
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

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class TimeSlotsController {

    @FXML private TableView<ServiceTimeSlot> timeSlotsTable;
    @FXML private TableColumn<ServiceTimeSlot, Integer> idColumn;
    @FXML private TableColumn<ServiceTimeSlot, String> serviceColumn;
    @FXML private TableColumn<ServiceTimeSlot, BigDecimal> priceColumn;
    @FXML private TableColumn<ServiceTimeSlot, Integer> maxAnimalsColumn;
    @FXML private TableColumn<ServiceTimeSlot, String> startColumn;
    @FXML private TableColumn<ServiceTimeSlot, String> endColumn;
    @FXML private TableColumn<ServiceTimeSlot, String> availableColumn;
    @FXML private TableColumn<ServiceTimeSlot, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<ServiceTimeSlot, LocalDateTime> updatedAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> serviceFilter;
    @FXML private ComboBox<String> availableFilter;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private final ServiceTimeSlotRepository timeSlotRepository = new ServiceTimeSlotRepository();
    private final ServiceRepository serviceRepository = new ServiceRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<ServiceTimeSlot> timeSlots = FXCollections.observableArrayList();

    private Company company;
    private List<Service> services = List.of();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        serviceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getService().getName()));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        maxAnimalsColumn.setCellValueFactory(new PropertyValueFactory<>("maxAnimals"));
        startColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Converters.DATE_TIME_FORMAT.format(
                        cell.getValue().getStartDateTime())));
        endColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Converters.DATE_TIME_FORMAT.format(
                        cell.getValue().getEndDateTime())));
        availableColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().isAvailable())));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        User user = Session.requireUser();
        company = companyRepository.findByManager(user);
        services = company == null
                ? List.of() : serviceRepository.findByCompanyWithTimeSlots(company);
        List<String> serviceOptions = new ArrayList<>(List.of(TableFilters.ALL));
        for (Service service : services) {
            serviceOptions.add(service.getName());
        }

        TableFilters.install(searchField, timeSlotsTable, timeSlots, TimeSlotsController::searchText)
                .addFilter(serviceFilter, serviceOptions, Function.identity(),
                        (timeSlot, service) -> timeSlot.getService().getName().equals(service))
                .addBooleanFilter(availableFilter,
                        (timeSlot, available) -> timeSlot.isAvailable() == available);

        Tables.bindSelection(timeSlotsTable, editButton, deleteButton);
        reloadTimeSlots();
    }

    private void reloadTimeSlots() {
        if (company != null) {
            timeSlots.setAll(timeSlotRepository.findByCompany(company));
        }
    }

    @FXML protected void onAddClick() throws IOException {
        openTimeSlotForm(null);
    }

    @FXML protected void onEditClick() throws IOException {
        ServiceTimeSlot selected = timeSlotsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openTimeSlotForm(selected);
    }

    private void openTimeSlotForm(ServiceTimeSlot editTarget) throws IOException {
        SceneManager.showModal("company-manager/forms/time-slot.fxml",
                editTarget == null ? "Add time slot" : "Edit time slot",
                (TimeSlotFormController form) -> {
                    form.setServices(services);
                    if (editTarget != null) {
                        form.setEditTarget(
                                timeSlotRepository.findByIdWithServiceAndReservations(editTarget.getId()));
                    }
                    form.setOnSaved(this::reloadTimeSlots);
                });
    }

    @FXML protected void onDeleteClick() {
        ServiceTimeSlot selected = timeSlotsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!Alerts.confirm("Delete time slot", "Delete time slot "
                + Converters.DATE_TIME_FORMAT.format(selected.getStartDateTime())
                + " - " + Converters.DATE_TIME_FORMAT.format(selected.getEndDateTime())
                + " of \"" + selected.getService().getName() + "\"? This cannot be undone.")) {
            return;
        }

        try {
            timeSlotRepository.delete(selected);
            reloadTimeSlots();
        } catch (RuntimeException e) {
            Alerts.error("Time slot was not deleted",
                    "The time slot still has reservations that must be removed first.");
        }
    }

    private static String searchText(ServiceTimeSlot timeSlot) {
        return String.join(" ",
                timeSlot.getService().getName(),
                timeSlot.getPrice().toPlainString(),
                Converters.DATE_TIME_FORMAT.format(timeSlot.getStartDateTime()),
                Converters.DATE_TIME_FORMAT.format(timeSlot.getEndDateTime()),
                String.valueOf(timeSlot.isAvailable()));
    }
}
