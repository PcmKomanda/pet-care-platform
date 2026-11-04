package app.controller.petowner.forms;

import app.enums.PetSpecies;
import app.model.Pet;
import app.model.User;
import app.repository.PetRepository;
import app.repository.UserRepository;
import app.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PetFormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private ComboBox<PetSpecies> speciesField;
    @FXML private TextField breedField;
    @FXML private DatePicker birthDateField;
    @FXML private TextField weightField;

    private final PetRepository petRepository = new PetRepository();
    private final UserRepository userRepository = new UserRepository();

    private Pet editTarget;
    private Runnable onSaved;

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML public void initialize() {
        speciesField.getItems().addAll(PetSpecies.values());
        speciesField.getSelectionModel().selectFirst();
    }

    public void setEditTarget(Pet pet) {
        this.editTarget = pet;
        formTitleLabel.setText("Edit pet");
        nameField.setText(pet.getName());
        descriptionField.setText(pet.getDescription());
        speciesField.getSelectionModel().select(pet.getSpecies());
        breedField.setText(pet.getBreed());
        birthDateField.setValue(pet.getBirthDate());
        weightField.setText(pet.getWeight().toPlainString());
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
            PetSpecies species = speciesField.getSelectionModel().getSelectedItem();
            if (species == null) {
                throw new IllegalArgumentException("Select a species.");
            }
            String name = requiredText(nameField.getText(), "Name cannot be empty.");
            String description = optionalText(descriptionField.getText());
            String breed = optionalText(breedField.getText());
            LocalDate birthDate = birthDateField.getValue();
            if (birthDate == null) {
                throw new IllegalArgumentException("Birth date cannot be null or in the future.");
            }
            BigDecimal weight = parseWeight(weightField.getText());

            if (editTarget == null) {
                User user = Session.getCurrentUser();
                if (user == null) {
                    throw new IllegalArgumentException("You must be signed in to add a pet.");
                }
                User owner = userRepository.findByIdWithPets(user.getId());
                Pet pet = new Pet(name, description, species, breed, birthDate, weight, owner);
                petRepository.save(pet);
            } else {
                editTarget.updateDetails(name, description, species, breed, birthDate, weight);
                petRepository.update(editTarget);
            }

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Pet was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private static String requiredText(String text, String errorMessage) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return text.trim();
    }

    private static String optionalText(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    private static BigDecimal parseWeight(String text) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Weight must be a positive number.");
        }
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
