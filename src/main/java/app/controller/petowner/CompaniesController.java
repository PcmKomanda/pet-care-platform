package app.controller.petowner;

import app.controller.common.ProfileCommentsController;
import app.controller.petowner.forms.CompanyEmployeesController;
import app.model.Company;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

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
    private final FilteredList<Company> visibleCompanies =
            new FilteredList<>(companies, company -> true);

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        companiesTable.setItems(visibleCompanies);

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        companiesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, company) -> {
            commentsButton.setDisable(company == null);
            employeesButton.setDisable(company == null);
        });

        companies.setAll(companyRepository.findAllWithManager());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        visibleCompanies.setPredicate(company ->
                query.isEmpty() || searchText(company).contains(query));
    }

    private static String searchText(Company company) {
        return String.join(" ",
                company.getName(),
                company.getCity() == null ? "" : company.getCity(),
                company.getAddress() == null ? "" : company.getAddress(),
                company.getEmail() == null ? "" : company.getEmail()).toLowerCase();
    }

    @FXML protected void onEmployeesClick() throws IOException {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        CompanyEmployeesController view = SceneManager.switchScene(stage,
                "pet-owner/forms/company-employees.fxml", "Company employees");
        view.setCompany(selected);
        stage.showAndWait();
    }

    @FXML protected void onCommentsClick() throws IOException {
        Company selected = companiesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ProfileCommentsController view = SceneManager.switchScene(stage,
                "common/profile-comments.fxml", "Company comments");
        view.setCompany(selected);
        stage.showAndWait();
    }
}
