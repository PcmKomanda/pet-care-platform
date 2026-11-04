package app.controller.common;

import app.enums.UserRole;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MyCompanyController {

    @FXML private Label companyMessageLabel;
    @FXML private TableView<User> employeesTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private Button companyCommentsButton;
    @FXML private Button employeeCommentsButton;

    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<User> employees = FXCollections.observableArrayList();

    private Company company;

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        employeesTable.setItems(employees);

        employeesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, user) ->
                employeeCommentsButton.setDisable(user == null));

        User current = Session.getCurrentUser();
        if (current == null) {
            companyMessageLabel.setText("No user is signed in.");
            companyCommentsButton.setDisable(true);
            return;
        }
        company = resolveCompany(current);
        if (company == null) {
            companyMessageLabel.setText("You are not part of any company.");
            companyCommentsButton.setDisable(true);
            return;
        }
        companyMessageLabel.setText(current.getRole() == UserRole.COMPANY_MANAGER
                ? "Managing: " + company.getName()
                : "Employed by: " + company.getName());
        employees.setAll(userRepository.findByEmployerCompany(company));
    }

    private Company resolveCompany(User current) {
        if (current.getRole() == UserRole.COMPANY_MANAGER) {
            return companyRepository.findByManager(current);
        }
        User user = userRepository.findByIdWithEmployerCompany(current.getId());
        return user == null ? null : user.getEmployerCompany();
    }

    @FXML protected void onCompanyCommentsClick() throws IOException {
        if (company == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ProfileCommentsController view = SceneManager.switchScene(stage,
                "common/profile-comments.fxml", "Company comments");
        view.setCompany(company);
        stage.showAndWait();
    }

    @FXML protected void onEmployeeCommentsClick() throws IOException {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ProfileCommentsController view = SceneManager.switchScene(stage,
                "common/profile-comments.fxml", "Employee comments");
        view.setProfileOwner(selected);
        stage.showAndWait();
    }
}
