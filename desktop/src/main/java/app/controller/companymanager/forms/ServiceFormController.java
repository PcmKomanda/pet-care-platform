package app.controller.companymanager.forms;

import app.controller.common.FormController;
import app.enums.PetSpecies;
import app.enums.ServiceLocation;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import app.model.Company;
import app.model.Service;
import app.model.User;
import app.repository.ServiceRepository;
import app.repository.UserRepository;
import app.util.Converters;
import app.util.FormParsing;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ServiceFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private ComboBox<ServiceType> typeField;
    @FXML private ComboBox<ServiceLocation> locationField;
    @FXML private TextField durationField;
    @FXML private CheckBox dogBox;
    @FXML private CheckBox catBox;
    @FXML private CheckBox birdBox;
    @FXML private CheckBox rabbitBox;
    @FXML private CheckBox fishBox;
    @FXML private CheckBox otherBox;
    @FXML private TextField minWeightField;
    @FXML private TextField maxWeightField;
    @FXML private ComboBox<ServiceStatus> statusField;
    @FXML private ListView<User> performersField;

    private final ServiceRepository serviceRepository = new ServiceRepository();
    private final UserRepository userRepository = new UserRepository();

    private final Map<Integer, BooleanProperty> performerSelection = new HashMap<>();

    private Company company;
    private Service editTarget;

    public void setCompany(Company company) {
        this.company = company;
        loadPerformers();
    }

    private void loadPerformers() {
        StringConverter<User> converter = Converters.display(
                user -> user == null ? "" : user.getFullName());
        Callback<User, ObservableValue<Boolean>> selectedProperty =
                user -> performerSelection.computeIfAbsent(user.getId(), id -> new SimpleBooleanProperty(false));
        performersField.setCellFactory(CheckBoxListCell.forListView(selectedProperty, converter));

        List<User> employees = userRepository.findByEmployerCompanyWithPerformedServices(company);
        for (User employee : employees) {
            performerSelection.put(employee.getId(), new SimpleBooleanProperty(false));
        }
        performersField.setItems(FXCollections.observableArrayList(employees));
    }

    public void setEditTarget(Service service) {
        this.editTarget = service;
        formTitleLabel.setText("Edit service");
        nameField.setText(service.getName());
        descriptionField.setText(service.getDescription());
        typeField.getSelectionModel().select(service.getType());
        locationField.getSelectionModel().select(service.getLocation());
        durationField.setText(String.valueOf(service.getDurationMinutes()));
        setSpeciesSelected(service.getSpecies());
        minWeightField.setText(service.getMinPetWeight() == null
                ? "" : service.getMinPetWeight().toPlainString());
        maxWeightField.setText(service.getMaxPetWeight() == null
                ? "" : service.getMaxPetWeight().toPlainString());
        statusField.getSelectionModel().select(service.getStatus());
        selectCurrentPerformers(service);
    }

    private void selectCurrentPerformers(Service service) {
        for (User performer : service.getPerformers()) {
            BooleanProperty selected = performerSelection.get(performer.getId());
            if (selected == null) {
                performerSelection.put(performer.getId(), new SimpleBooleanProperty(true));
                performersField.getItems().add(performer);
            } else {
                selected.set(true);
            }
        }
    }

    @FXML public void initialize() {
        typeField.getItems().addAll(ServiceType.values());
        statusField.getItems().addAll(ServiceStatus.values());
        typeField.getSelectionModel().selectFirst();
        statusField.getSelectionModel().selectFirst();
        locationField.getItems().addAll(ServiceLocation.values());
        locationField.setConverter(Converters.display(ServiceFormController::locationText));
        locationField.getSelectionModel().selectFirst();
    }

    private static String locationText(ServiceLocation location) {
        return location == ServiceLocation.AT_COMPANY ? "At company" : "At owner's home";
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            List<PetSpecies> species = selectedSpecies();
            if (species.isEmpty()) {
                throw new IllegalArgumentException("Select at least one species.");
            }
            int duration = FormParsing.parseInt(durationField.getText(),
                    "Duration must be a positive integer.");
            BigDecimal minWeight = FormParsing.parseOptionalBigDecimal(minWeightField.getText(),
                    "Minimum weight must be a number.");
            BigDecimal maxWeight = FormParsing.parseOptionalBigDecimal(maxWeightField.getText(),
                    "Maximum weight must be a number.");

            if (editTarget == null) {
                Service service = new Service(
                        nameField.getText(),
                        descriptionField.getText(),
                        typeField.getSelectionModel().getSelectedItem(),
                        locationField.getSelectionModel().getSelectedItem(),
                        duration,
                        species,
                        minWeight,
                        maxWeight,
                        statusField.getSelectionModel().getSelectedItem(),
                        company);
                for (User performer : selectedPerformers()) {
                    performer.addPerformedService(service);
                }
                serviceRepository.save(service);
            } else {
                editTarget.updateDetails(
                        nameField.getText(),
                        descriptionField.getText(),
                        typeField.getSelectionModel().getSelectedItem(),
                        locationField.getSelectionModel().getSelectedItem(),
                        duration,
                        species,
                        minWeight,
                        maxWeight,
                        statusField.getSelectionModel().getSelectedItem());
                applyPerformerChanges(editTarget);
                serviceRepository.update(editTarget);
            }
        }, "Service was not saved");
    }

    private List<User> selectedPerformers() {
        return performersField.getItems().stream()
                .filter(user -> performerSelection.get(user.getId()).get())
                .collect(Collectors.toList());
    }

    private void applyPerformerChanges(Service service) {
        Set<Integer> currentIds = service.getPerformers().stream()
                .map(User::getId)
                .collect(Collectors.toSet());
        for (User performer : performersField.getItems()) {
            boolean selected = performerSelection.get(performer.getId()).get();
            boolean isCurrent = currentIds.contains(performer.getId());
            if (selected && !isCurrent) {
                performer.addPerformedService(service);
            } else if (!selected && isCurrent) {
                performer.removePerformedService(service);
            }
        }
    }

    private List<PetSpecies> selectedSpecies() {
        List<PetSpecies> species = new ArrayList<>();
        if (dogBox.isSelected()) species.add(PetSpecies.DOG);
        if (catBox.isSelected()) species.add(PetSpecies.CAT);
        if (birdBox.isSelected()) species.add(PetSpecies.BIRD);
        if (rabbitBox.isSelected()) species.add(PetSpecies.RABBIT);
        if (fishBox.isSelected()) species.add(PetSpecies.FISH);
        if (otherBox.isSelected()) species.add(PetSpecies.OTHER);
        return species;
    }

    private void setSpeciesSelected(List<PetSpecies> species) {
        dogBox.setSelected(species.contains(PetSpecies.DOG));
        catBox.setSelected(species.contains(PetSpecies.CAT));
        birdBox.setSelected(species.contains(PetSpecies.BIRD));
        rabbitBox.setSelected(species.contains(PetSpecies.RABBIT));
        fishBox.setSelected(species.contains(PetSpecies.FISH));
        otherBox.setSelected(species.contains(PetSpecies.OTHER));
    }
}
