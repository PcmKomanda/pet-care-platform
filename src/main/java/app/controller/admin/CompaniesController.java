package app.controller.admin;

import app.controller.admin.forms.CompanyFormController;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.util.Alerts;
import app.util.SceneManager;
import app.util.TableFilters;
import app.util.Tables;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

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
        managerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getManager() == null ? "" : cell.getValue().getManager().getFullName()));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        Tables.bindSelection(companiesTable, editButton, deleteButton);

        TableFilters.install(searchField, companiesTable, companies, CompaniesController::searchText);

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

        if (!Alerts.confirm("Delete company", "Delete company \"" + selected.getName()
                + "\"? This cannot be undone.")) {
            return;
        }

        try {
            companyRepository.delete(selected);
            reloadCompanies();
        } catch (RuntimeException e) {
            Alerts.error("Company was not deleted", "The company still has linked records "
                    + "(services, employees, reviews or comments) that must be removed first.");
        }
    }

    private void openCompanyForm(Company editTarget) throws IOException {
        SceneManager.showModal("admin/forms/company.fxml",
                editTarget == null ? "Add company" : "Edit company",
                (CompanyFormController form) -> {
                    if (editTarget != null) {
                        form.setEditTarget(editTarget);
                    }
                    form.setOnSaved(this::reloadCompanies);
                });
    }
}
