package app.controller.companymanager.forms;

import app.enums.PetSpecies;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import app.model.Company;
import app.model.Service;
import app.repository.ServiceRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Add/Edit service dialog of the company manager shell. The company is fixed to
 * the one the signed-in manager manages and is not editable in the form.
 */
public class ServiceFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private ComboBox<ServiceType> typeField;
    @FXML private TextField durationField;
    @FXML private CheckBox dogBox;
    @FXML private CheckBox catBox;
    @FXML private CheckBox birdBox;
    @FXML private CheckBox rabbitBox;
    @FXML private CheckBox otherBox;
    @FXML private TextField minWeightField;
    @FXML private TextField maxWeightField;
    @FXML private ComboBox<ServiceStatus> statusField;

    private final ServiceRepository serviceRepository = new ServiceRepository();

    private Company company;
    private Service editTarget;
    private Runnable onSaved;

    /** The company the new service belongs to; must be set before the dialog is shown. */
    public void setCompany(Company company) {
        this.company = company;
    }

    /** Called after a service was saved, so the opening view can refresh itself. */
    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    /** Switches the dialog into edit mode and pre-fills the form with the service's data. */
    public void setEditTarget(Service service) {
        this.editTarget = service;
        formTitleLabel.setText("Edit service");
        nameField.setText(service.getName());
        descriptionField.setText(service.getDescription());
        typeField.getSelectionModel().select(service.getType());
        durationField.setText(String.valueOf(service.getDurationMinutes()));
        setSpeciesSelected(service.getSpecies());
        minWeightField.setText(service.getMinPetWeight().toPlainString());
        maxWeightField.setText(service.getMaxPetWeight().toPlainString());
        statusField.getSelectionModel().select(service.getStatus());
    }

    @FXML public void initialize() {
        typeField.getItems().addAll(ServiceType.values());
        statusField.getItems().addAll(ServiceStatus.values());
        typeField.getSelectionModel().selectFirst();
        statusField.getSelectionModel().selectFirst();
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
            List<PetSpecies> species = selectedSpecies();
            if (species.isEmpty()) {
                throw new IllegalArgumentException("Select at least one species.");
            }
            int duration = parseInt(durationField.getText(),
                    "Duration must be a positive integer.");
            BigDecimal minWeight = parseBigDecimal(minWeightField.getText(),
                    "Minimum weight must be a number.");
            BigDecimal maxWeight = parseBigDecimal(maxWeightField.getText(),
                    "Maximum weight must be a number.");

            if (editTarget == null) {
                serviceRepository.save(new Service(
                        nameField.getText(),
                        descriptionField.getText(),
                        typeField.getSelectionModel().getSelectedItem(),
                        duration,
                        species,
                        minWeight,
                        maxWeight,
                        statusField.getSelectionModel().getSelectedItem(),
                        company));
            } else {
                editTarget.updateDetails(
                        nameField.getText(),
                        descriptionField.getText(),
                        typeField.getSelectionModel().getSelectedItem(),
                        duration,
                        species,
                        minWeight,
                        maxWeight,
                        statusField.getSelectionModel().getSelectedItem());
                serviceRepository.update(editTarget);
            }

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Service was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private List<PetSpecies> selectedSpecies() {
        List<PetSpecies> species = new ArrayList<>();
        if (dogBox.isSelected()) species.add(PetSpecies.DOG);
        if (catBox.isSelected()) species.add(PetSpecies.CAT);
        if (birdBox.isSelected()) species.add(PetSpecies.BIRD);
        if (rabbitBox.isSelected()) species.add(PetSpecies.RABBIT);
        if (otherBox.isSelected()) species.add(PetSpecies.OTHER);
        return species;
    }

    private void setSpeciesSelected(List<PetSpecies> species) {
        dogBox.setSelected(species.contains(PetSpecies.DOG));
        catBox.setSelected(species.contains(PetSpecies.CAT));
        birdBox.setSelected(species.contains(PetSpecies.BIRD));
        rabbitBox.setSelected(species.contains(PetSpecies.RABBIT));
        otherBox.setSelected(species.contains(PetSpecies.OTHER));
    }

    private int parseInt(String text, String errorMessage) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private BigDecimal parseBigDecimal(String text, String errorMessage) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
