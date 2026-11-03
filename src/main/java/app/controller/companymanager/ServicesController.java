package app.controller.companymanager;

import app.controller.companymanager.forms.ServiceFormController;
import app.enums.PetSpecies;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import app.model.Company;
import app.model.Service;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.ServiceRepository;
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
import java.util.stream.Collectors;

/**
 * Services section of the company manager shell - lists only the services
 * of the company the signed-in manager manages.
 */
public class ServicesController {

    private static final String ALL = "All";

    @FXML private TableView<Service> servicesTable;
    @FXML private TableColumn<Service, Integer> idColumn;
    @FXML private TableColumn<Service, String> nameColumn;
    @FXML private TableColumn<Service, String> descriptionColumn;
    @FXML private TableColumn<Service, String> typeColumn;
    @FXML private TableColumn<Service, Integer> durationColumn;
    @FXML private TableColumn<Service, String> speciesColumn;
    @FXML private TableColumn<Service, BigDecimal> minWeightColumn;
    @FXML private TableColumn<Service, BigDecimal> maxWeightColumn;
    @FXML private TableColumn<Service, String> statusColumn;
    @FXML private TableColumn<Service, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Service, LocalDateTime> updatedAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> speciesFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private final ServiceRepository serviceRepository = new ServiceRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<Service> services = FXCollections.observableArrayList();
    private final FilteredList<Service> visibleServices = new FilteredList<>(services, service -> true);

    private Company company;

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        typeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getType().toString()));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("durationMinutes"));
        speciesColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSpecies().stream()
                .map(Enum::toString)
                .collect(Collectors.joining(", "))));
        minWeightColumn.setCellValueFactory(new PropertyValueFactory<>("minPetWeight"));
        maxWeightColumn.setCellValueFactory(new PropertyValueFactory<>("maxPetWeight"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        servicesTable.setItems(visibleServices);
        setupFilters();

        servicesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, service) -> {
            editButton.setDisable(service == null);
            deleteButton.setDisable(service == null);
        });

        User user = Session.getCurrentUser();
        company = user == null ? null : companyRepository.findByManager(user);
        reloadServices();
    }

    private void reloadServices() {
        if (company != null) {
            services.setAll(serviceRepository.findByCompanyWithSpecies(company));
        }
    }

    @FXML protected void onAddClick() throws IOException {
        openServiceForm(null);
    }

    @FXML protected void onEditClick() throws IOException {
        Service selected = servicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openServiceForm(selected);
    }

    private void openServiceForm(Service editTarget) throws IOException {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ServiceFormController form = SceneManager.switchScene(stage, "company-manager/forms/service.fxml",
                editTarget == null ? "Add service" : "Edit service");
        form.setCompany(company);
        if (editTarget != null) {
            form.setEditTarget(editTarget);
        }
        form.setOnSaved(this::reloadServices);
        stage.showAndWait();
    }

    @FXML protected void onDeleteClick() {
        Service selected = servicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete service");
        confirmation.setContentText("Delete service \"" + selected.getName()
                + "\"? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            serviceRepository.delete(selected);
            reloadServices();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Service was not deleted");
            error.setContentText("The service still has reservations that must be removed first.");
            error.showAndWait();
        }
    }

    private void setupFilters() {
        fillFilter(typeFilter, ServiceType.values());
        fillFilter(speciesFilter, PetSpecies.values());
        fillFilter(statusFilter, ServiceStatus.values());

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        typeFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
        speciesFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void fillFilter(ComboBox<String> filter, Enum<?>[] values) {
        filter.getItems().add(ALL);
        for (Enum<?> value : values) {
            filter.getItems().add(value.toString());
        }
        filter.getSelectionModel().selectFirst();
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        ServiceType type = selectedValue(typeFilter, ServiceType.class);
        PetSpecies species = selectedValue(speciesFilter, PetSpecies.class);
        ServiceStatus status = selectedValue(statusFilter, ServiceStatus.class);
        visibleServices.setPredicate(service ->
                (query.isEmpty() || searchText(service).contains(query))
                        && (type == null || service.getType() == type)
                        && (species == null || service.getSpecies().contains(species))
                        && (status == null || service.getStatus() == status));
    }

    private <E extends Enum<E>> E selectedValue(ComboBox<String> filter, Class<E> type) {
        String value = filter.getValue();
        return ALL.equals(value) ? null : Enum.valueOf(type, value);
    }

    private static String searchText(Service service) {
        return String.join(" ",
                service.getName(),
                service.getType().toString(),
                service.getDurationMinutes() + " min",
                service.getSpecies().stream()
                        .map(Enum::toString)
                        .collect(Collectors.joining(" ")),
                service.getStatus().toString()).toLowerCase();
    }
}
