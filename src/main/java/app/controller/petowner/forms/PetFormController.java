package app.controller.petowner.forms;

import app.controller.common.FormController;
import app.enums.PetSpecies;
import app.model.Pet;
import app.model.User;
import app.repository.PetRepository;
import app.repository.UserRepository;
import app.util.FormParsing;
import app.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PetFormController extends FormController {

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
        save(event, () -> {
            PetSpecies species = speciesField.getSelectionModel().getSelectedItem();
            if (species == null) {
                throw new IllegalArgumentException("Select a species.");
            }
            String name = FormParsing.textOrNull(nameField);
            if (name == null) {
                throw new IllegalArgumentException("Name cannot be empty.");
            }
            String description = FormParsing.textOrNull(descriptionField);
            if (breedField.getText() == null) {
                throw new IllegalArgumentException("Breed cannot be empty.");
            }
            String breed = FormParsing.textOrNull(breedField);
            LocalDate birthDate = birthDateField.getValue();
            if (birthDate == null) {
                throw new IllegalArgumentException("Birth date cannot be null or in the future.");
            }
            BigDecimal weight = FormParsing.parseBigDecimal(weightField.getText(),
                    "Weight must be a positive number.");

            if (editTarget == null) {
                User owner = userRepository.findByIdWithPets(Session.requireUser().getId());
                Pet pet = new Pet(name, description, species, breed, birthDate, weight, owner);
                petRepository.save(pet);
            } else {
                editTarget.updateDetails(name, description, species, breed, birthDate, weight);
                petRepository.update(editTarget);
            }
        }, "Pet was not saved");
    }
}
