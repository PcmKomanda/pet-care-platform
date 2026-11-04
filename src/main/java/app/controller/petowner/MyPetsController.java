package app.controller.petowner;

import app.controller.petowner.forms.PetFormController;
import app.enums.PetSpecies;
import app.model.Pet;
import app.model.User;
import app.repository.PetRepository;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MyPetsController {

    private static final String ALL = "All";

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
    private final FilteredList<Pet> visiblePets = new FilteredList<>(pets, pet -> true);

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

        petsTable.setItems(visiblePets);
        setupFilters();

        petsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, pet) -> {
            editButton.setDisable(pet == null);
            deleteButton.setDisable(pet == null);
        });

        reloadPets();
    }

    private void reloadPets() {
        User user = Session.getCurrentUser();
        if (user != null) {
            pets.setAll(petRepository.findByOwner(user));
        }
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
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        PetFormController form = SceneManager.switchScene(stage,
                "pet-owner/forms/pet.fxml",
                editTarget == null ? "Add pet" : "Edit pet");
        if (editTarget != null) {
            form.setEditTarget(petRepository.findById(editTarget.getId()));
        }
        form.setOnSaved(this::reloadPets);
        stage.showAndWait();
    }

    @FXML protected void onDeleteClick() {
        Pet selected = petsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete pet");
        confirmation.setContentText("Delete pet \"" + selected.getName()
                + "\"? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            petRepository.delete(selected);
            reloadPets();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Pet was not deleted");
            error.setContentText("The pet still has reservations that must be removed first.");
            error.showAndWait();
        }
    }

    private void setupFilters() {
        speciesFilter.getItems().add(ALL);
        for (PetSpecies species : PetSpecies.values()) {
            speciesFilter.getItems().add(species.name());
        }
        speciesFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        speciesFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String species = ALL.equals(speciesFilter.getValue()) ? null : speciesFilter.getValue();
        visiblePets.setPredicate(pet ->
                (query.isEmpty() || searchText(pet).contains(query))
                        && (species == null || pet.getSpecies().name().equals(species)));
    }

    private static String searchText(Pet pet) {
        return String.join(" ",
                pet.getName(),
                pet.getDescription() == null ? "" : pet.getDescription(),
                pet.getSpecies().name(),
                pet.getBreed() == null ? "" : pet.getBreed(),
                String.valueOf(pet.getBirthDate()),
                pet.getWeight().toPlainString()).toLowerCase();
    }
}
