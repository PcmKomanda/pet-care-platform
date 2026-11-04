package app.controller.petowner;

import app.controller.petowner.forms.PetFormController;
import app.enums.PetSpecies;
import app.model.Pet;
import app.repository.PetRepository;
import app.util.Alerts;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MyPetsController {

    @FXML private TableView<Pet> petsTable;
    @FXML private TableColumn<Pet, Integer> idColumn;
    @FXML private TableColumn<Pet, String> nameColumn;
    @FXML private TableColumn<Pet, String> descriptionColumn;
    @FXML private TableColumn<Pet, String> speciesColumn;
    @FXML private TableColumn<Pet, String> breedColumn;
    @FXML private TableColumn<Pet, LocalDate> birthDateColumn;
    @FXML private TableColumn<Pet, BigDecimal> weightColumn;
    @FXML private TableColumn<Pet, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Pet, LocalDateTime> updatedAtColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> speciesFilter;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private final PetRepository petRepository = new PetRepository();
    private final ObservableList<Pet> pets = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        speciesColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getSpecies().name()));
        breedColumn.setCellValueFactory(new PropertyValueFactory<>("breed"));
        birthDateColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        TableFilters.install(searchField, petsTable, pets, MyPetsController::searchText)
                .addEnumFilter(speciesFilter, PetSpecies.class,
                        (pet, species) -> pet.getSpecies() == species);

        Tables.bindSelection(petsTable, editButton, deleteButton);

        reloadPets();
    }

    private void reloadPets() {
        pets.setAll(petRepository.findByOwner(Session.requireUser()));
    }

    @FXML protected void onAddClick() throws IOException {
        openPetForm(null);
    }

    @FXML protected void onEditClick() throws IOException {
        Pet selected = petsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openPetForm(selected);
    }

    private void openPetForm(Pet editTarget) throws IOException {
        SceneManager.showModal("pet-owner/forms/pet.fxml",
                editTarget == null ? "Add pet" : "Edit pet",
                (PetFormController form) -> {
                    if (editTarget != null) {
                        form.setEditTarget(petRepository.findById(editTarget.getId()));
                    }
                    form.setOnSaved(this::reloadPets);
                });
    }

    @FXML protected void onDeleteClick() {
        Pet selected = petsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!Alerts.confirm("Delete pet", "Delete pet \"" + selected.getName()
                + "\"? This cannot be undone.")) {
            return;
        }

        try {
            petRepository.delete(selected);
            reloadPets();
        } catch (RuntimeException e) {
            Alerts.error("Pet was not deleted",
                    "The pet still has reservations that must be removed first.");
        }
    }

    private static String searchText(Pet pet) {
        return String.join(" ",
                pet.getName(),
                pet.getDescription() == null ? "" : pet.getDescription(),
                pet.getSpecies().name(),
                pet.getBreed() == null ? "" : pet.getBreed(),
                String.valueOf(pet.getBirthDate()),
                pet.getWeight().toPlainString());
    }
}
