package app.controller.petowner;

import app.controller.common.ProfileCommentsController;
import app.controller.petowner.forms.CompanyEmployeesController;
import app.model.Company;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.TableFilters;
import app.util.Tables;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

public class CompaniesController {

    @FXML private TableView<Company> companiesTable;
    @FXML private TableColumn<Company, Integer> idColumn;
    @FXML private TableColumn<Company, String> nameColumn;
    @FXML private TableColumn<Company, String> cityColumn;
    @FXML private TableColumn<Company, String> addressColumn;
    @FXML private TableColumn<Company, String> emailColumn;
    @FXML private TextField searchField;
    @FXML private Button commentsButton;
    @FXML private Button employeesButton;

    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<Company> companies = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableFilters.install(searchField, companiesTable, companies, CompaniesController::searchText);

        Tables.bindSelection(companiesTable, commentsButton, employeesButton);

        companies.setAll(companyRepository.findAllWithManager());
    }

    private static String searchText(Company company) {
        return String.join(" ",
                company.getName(),
                company.getCity() == null ? "" : company.getCity(),
                company.getAddress() == null ? "" : company.getAddress(),
                company.getEmail() == null ? "" : company.getEmail());
    }

    @FXML protected void onEmployeesClick() throws IOException {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        SceneManager.showModal("pet-owner/forms/company-employees.fxml", "Company employees",
                (CompanyEmployeesController view) -> view.setCompany(selected));
    }

    @FXML protected void onCommentsClick() throws IOException {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        SceneManager.showModal("common/profile-comments.fxml", "Company comments",
                (ProfileCommentsController view) -> view.setCompany(selected));
    }
}
