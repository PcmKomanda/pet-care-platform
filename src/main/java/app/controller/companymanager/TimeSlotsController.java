package app.controller.companymanager;

import app.controller.companymanager.forms.TimeSlotFormController;
import app.model.Company;
import app.model.Service;
import app.model.ServiceTimeSlot;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ServiceRepository;
import app.repository.ServiceTimeSlotRepository;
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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TimeSlotsController {

    private static final String ALL = "All";
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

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
    private final FilteredList<ServiceTimeSlot> visibleTimeSlots =
            new FilteredList<>(timeSlots, timeSlot -> true);

    private Company company;
    private List<Service> services;

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        serviceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getService().getName()));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        maxAnimalsColumn.setCellValueFactory(new PropertyValueFactory<>("maxAnimals"));
        startColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_TIME_FORMAT.format(cell.getValue().getStartDateTime())));
        endColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_TIME_FORMAT.format(cell.getValue().getEndDateTime())));
        availableColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().isAvailable())));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        timeSlotsTable.setItems(visibleTimeSlots);
        setupFilters();

        timeSlotsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, timeSlot) -> {
            editButton.setDisable(timeSlot == null);
            deleteButton.setDisable(timeSlot == null);
        });

        User user = Session.getCurrentUser();
        company = user == null ? null : companyRepository.findByManager(user);
        if (company != null) {
            services = serviceRepository.findByCompanyWithTimeSlots(company);
            fillServiceFilter();
        }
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
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        TimeSlotFormController form = SceneManager.switchScene(stage,
                "company-manager/forms/time-slot.fxml",
                editTarget == null ? "Add time slot" : "Edit time slot");
        form.setServices(services);
        if (editTarget != null) {
            form.setEditTarget(timeSlotRepository.findByIdWithServiceAndReservations(editTarget.getId()));
        }
        form.setOnSaved(this::reloadTimeSlots);
        stage.showAndWait();
    }

    @FXML protected void onDeleteClick() {
        ServiceTimeSlot selected = timeSlotsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete time slot");
        confirmation.setContentText("Delete time slot "
                + DATE_TIME_FORMAT.format(selected.getStartDateTime())
                + " - " + DATE_TIME_FORMAT.format(selected.getEndDateTime())
                + " of \"" + selected.getService().getName() + "\"? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            timeSlotRepository.delete(selected);
            reloadTimeSlots();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Time slot was not deleted");
            error.setContentText("The time slot still has reservations that must be removed first.");
            error.showAndWait();
        }
    }

    private void setupFilters() {
        availableFilter.getItems().addAll(ALL, "true", "false");
        availableFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        serviceFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
        availableFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String service = ALL.equals(serviceFilter.getValue()) ? null : serviceFilter.getValue();
        String available = ALL.equals(availableFilter.getValue()) ? null : availableFilter.getValue();
        visibleTimeSlots.setPredicate(timeSlot ->
                (query.isEmpty() || searchText(timeSlot).contains(query))
                        && (service == null || timeSlot.getService().getName().equals(service))
                        && (available == null || String.valueOf(timeSlot.isAvailable()).equals(available)));
    }

    private void fillServiceFilter() {
        if (services == null) return;
        serviceFilter.getItems().add(ALL);
        for (Service service : services) {
            serviceFilter.getItems().add(service.getName());
        }
        serviceFilter.getSelectionModel().selectFirst();
    }

    private static String searchText(ServiceTimeSlot timeSlot) {
        return String.join(" ",
                timeSlot.getService().getName(),
                timeSlot.getPrice().toPlainString(),
                DATE_TIME_FORMAT.format(timeSlot.getStartDateTime()),
                DATE_TIME_FORMAT.format(timeSlot.getEndDateTime()),
                String.valueOf(timeSlot.isAvailable())).toLowerCase();
    }
}
