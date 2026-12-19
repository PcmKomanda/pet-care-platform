package app.controller.common;

import app.enums.PetSpecies;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import app.controller.companymanager.forms.ServiceFormController;
import app.model.Service;
import app.repository.ServiceRepository;
import app.util.Alerts;
import app.util.SceneManager;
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
import java.util.stream.Collectors;


public abstract class AbstractServicesController {

    @FXML protected TableView<Service> servicesTable;
    @FXML protected TableColumn<Service, Integer> idColumn;
    @FXML protected TableColumn<Service, String> nameColumn;
    @FXML protected TableColumn<Service, String> descriptionColumn;
    @FXML protected TableColumn<Service, String> typeColumn;
    @FXML protected TableColumn<Service, Integer> durationColumn;
    @FXML protected TableColumn<Service, String> speciesColumn;
    @FXML protected TableColumn<Service, BigDecimal> minWeightColumn;
    @FXML protected TableColumn<Service, BigDecimal> maxWeightColumn;
    @FXML protected TableColumn<Service, String> statusColumn;
    @FXML protected TableColumn<Service, LocalDateTime> createdAtColumn;
    @FXML protected TableColumn<Service, LocalDateTime> updatedAtColumn;
    @FXML protected TextField searchField;
    @FXML protected ComboBox<String> typeFilter;
    @FXML protected ComboBox<String> speciesFilter;
    @FXML protected ComboBox<String> statusFilter;
    @FXML protected Button editButton;
    @FXML protected Button deleteButton;

    protected final ServiceRepository serviceRepository = new ServiceRepository();
    protected final ObservableList<Service> services = FXCollections.observableArrayList();

    protected void setupCommonColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        typeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getType().toString()));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("durationMinutes"));
        speciesColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getSpecies().stream()
                        .map(Enum::toString)
                        .collect(Collectors.joining(", "))));
        minWeightColumn.setCellValueFactory(new PropertyValueFactory<>("minPetWeight"));
        maxWeightColumn.setCellValueFactory(new PropertyValueFactory<>("maxPetWeight"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
    }

    protected void installFilters() {
        TableFilters.install(searchField, servicesTable, services, AbstractServicesController::searchText)
                .addEnumFilter(typeFilter, ServiceType.class,
                        (service, type) -> service.getType() == type)
                .addEnumFilter(speciesFilter, PetSpecies.class,
                        (service, species) -> service.getSpecies().contains(species))
                .addEnumFilter(statusFilter, ServiceStatus.class,
                        (service, status) -> service.getStatus() == status);
    }

    protected void listenSelection() {
        Tables.bindSelection(servicesTable, editButton, deleteButton);
    }

    @FXML protected void onEditClick() throws IOException {
        Service selected = servicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        SceneManager.showModal("company-manager/forms/service.fxml", "Edit service",
                (ServiceFormController form) -> {
                    form.setCompany(selected.getCompany());
                    form.setEditTarget(
                            serviceRepository.findByIdWithSpeciesAndPerformers(selected.getId()));
                    form.setOnSaved(this::reloadServices);
                });
    }

    @FXML protected void onDeleteClick() {
        Service selected = servicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!Alerts.confirm("Delete service", "Delete service \"" + selected.getName()
                + "\"? This cannot be undone.")) {
            return;
        }

        try {
            serviceRepository.delete(selected);
            reloadServices();
        } catch (RuntimeException e) {
            Alerts.error("Service was not deleted",
                    "The service still has reservations that must be removed first.");
        }
    }

    protected static String searchText(Service service) {
        return String.join(" ",
                service.getName(),
                service.getType().toString(),
                service.getDurationMinutes() + " min",
                service.getSpecies().stream()
                        .map(Enum::toString)
                        .collect(Collectors.joining(" ")),
                service.getCompany() == null ? "" : service.getCompany().getName(),
                service.getStatus().toString());
    }

    protected abstract void reloadServices();
}
