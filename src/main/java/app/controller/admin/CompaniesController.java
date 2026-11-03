package app.controller.admin;

import app.controller.admin.forms.CompanyFormController;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.TableSearch;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ButtonType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;

public class CompaniesController {

    @FXML private TableView<Company> companiesTable;
    @FXML private TableColumn<Company, Integer> idColumn;
    @FXML private TableColumn<Company, String> nameColumn;
    @FXML private TableColumn<Company, String> descriptionColumn;
    @FXML private TableColumn<Company, String> cityColumn;
    @FXML private TableColumn<Company, String> addressColumn;
    @FXML private TableColumn<Company, String> phoneColumn;
    @FXML private TableColumn<Company, String> emailColumn;
    @FXML private TableColumn<Company, String> managerColumn;
    @FXML private TableColumn<Company, LocalDateTime> createdAtColumn;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TextField searchField;

    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<Company> companies = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        // PropertyValueFactory does not support nested paths like "manager.fullName".
        managerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getManager() == null ? "" : cell.getValue().getManager().getFullName()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        companiesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, company) -> {
            editButton.setDisable(company == null);
            deleteButton.setDisable(company == null);
        });

        TableSearch.bind(searchField, companiesTable, companies, CompaniesController::searchText);

        reloadCompanies();
    }

    private static String searchText(Company company) {
        User manager = company.getManager();
        return String.join(" ",
                company.getName(),
                company.getDescription() == null ? "" : company.getDescription(),
                company.getCity(),
                company.getAddress(),
                company.getPhoneNumber(),
                company.getEmail(),
                manager == null ? "" : manager.getFullName());
    }

    private void reloadCompanies() {
        companies.setAll(companyRepository.findAllWithManager());
    }

    @FXML protected void onAddClick() throws IOException {
        openCompanyForm(null);
    }

    @FXML protected void onEditClick() throws IOException {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openCompanyForm(selected);
    }

    @FXML protected void onDeleteClick() {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete company");
        confirmation.setContentText("Delete company \"" + selected.getName() + "\"? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            companyRepository.delete(selected);
            reloadCompanies();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Company was not deleted");
            error.setContentText("The company still has linked records (services, employees, "
                    + "reviews or comments) that must be removed first.");
            error.showAndWait();
        }
    }

    private void openCompanyForm(Company editTarget) throws IOException {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        CompanyFormController form = SceneManager.switchScene(stage, "admin/forms/company.fxml",
                editTarget == null ? "Add company" : "Edit company");
        if (editTarget != null) {
            form.setEditTarget(editTarget);
        }
        form.setOnSaved(this::reloadCompanies);
        stage.showAndWait();
    }
}
