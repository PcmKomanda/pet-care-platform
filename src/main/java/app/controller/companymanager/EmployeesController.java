package app.controller.companymanager;

import app.controller.companymanager.forms.EmployeeFormController;
import app.controller.common.ProfileCommentsController;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class EmployeesController {

    @FXML private TableView<User> employeesTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, String> statusColumn;
    @FXML private TextField searchField;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button commentsButton;

    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<User> employees = FXCollections.observableArrayList();
    private final FilteredList<User> visibleEmployees = new FilteredList<>(employees, user -> true);

    private Company company;

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        employeesTable.setItems(visibleEmployees);
        searchField.textProperty().addListener((obs, old, query) -> updateFilter());

        employeesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> {
            editButton.setDisable(user == null);
            deleteButton.setDisable(user == null);
            commentsButton.setDisable(user == null);
        });

        User user = Session.getCurrentUser();
        company = user == null ? null : companyRepository.findByManagerWithEmployees(user);
        reloadEmployees();
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        visibleEmployees.setPredicate(user ->
                query.isEmpty() || searchText(user).contains(query));
    }

    private static String searchText(User user) {
        return String.join(" ",
                user.getUsername(),
                user.getFullName(),
                user.getEmail()).toLowerCase();
    }

    private void reloadEmployees() {
        if (company != null) {
            employees.setAll(userRepository.findByEmployerCompany(company));
        }
    }

    @FXML protected void onAddClick() throws IOException {
        openEmployeeForm(null);
    }

    @FXML protected void onEditClick() throws IOException {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openEmployeeForm(selected);
    }

    private void openEmployeeForm(User editTarget) throws IOException {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        EmployeeFormController form = SceneManager.switchScene(stage, "company-manager/forms/employee.fxml",
                editTarget == null ? "Add employee" : "Edit employee");
        form.setCompany(company);
        if (editTarget != null) {
            form.setEditTarget(editTarget);
        }
        form.setOnSaved(this::reloadEmployees);
        stage.showAndWait();
    }

    @FXML protected void onCommentsClick() throws IOException {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ProfileCommentsController view = SceneManager.switchScene(stage,
                "common/profile-comments.fxml", "Employee comments");
        view.setProfileOwner(selected);
        stage.showAndWait();
    }

    @FXML protected void onDeleteClick() {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete employee");
        confirmation.setContentText("Delete the account of \"" + selected.getFullName()
                + "\"? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            userRepository.delete(selected);
            reloadEmployees();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Employee was not deleted");
            error.setContentText("The employee still has linked records (reservations, "
                    + "reviews, comments or messages) that must be removed first.");
            error.showAndWait();
        }
    }
}
