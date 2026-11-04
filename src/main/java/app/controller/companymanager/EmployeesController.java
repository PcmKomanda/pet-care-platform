package app.controller.companymanager;

import app.controller.companymanager.forms.EmployeeFormController;
import app.controller.common.ProfileCommentsController;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import app.util.Alerts;
import app.util.SceneManager;
import app.util.Session;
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

    private Company company;

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableFilters.install(searchField, employeesTable, employees, EmployeesController::searchText);

        Tables.bindSelection(employeesTable, editButton, deleteButton, commentsButton);

        company = companyRepository.findByManagerWithEmployees(Session.requireUser());
        reloadEmployees();
    }

    private static String searchText(User user) {
        return String.join(" ",
                user.getUsername(),
                user.getFullName(),
                user.getEmail());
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
        SceneManager.showModal("company-manager/forms/employee.fxml",
                editTarget == null ? "Add employee" : "Edit employee",
                (EmployeeFormController form) -> {
                    form.setCompany(company);
                    if (editTarget != null) {
                        form.setEditTarget(editTarget);
                    }
                    form.setOnSaved(this::reloadEmployees);
                });
    }

    @FXML protected void onCommentsClick() throws IOException {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        SceneManager.showModal("common/profile-comments.fxml", "Employee comments",
                (ProfileCommentsController view) -> view.setProfileOwner(selected));
    }

    @FXML protected void onDeleteClick() {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!Alerts.confirm("Delete employee", "Delete the account of \"" + selected.getFullName()
                + "\"? This cannot be undone.")) {
            return;
        }

        try {
            userRepository.delete(selected);
            reloadEmployees();
        } catch (RuntimeException e) {
            Alerts.error("Employee was not deleted", "The employee still has linked records "
                    + "(reservations, reviews, comments or messages) that must be removed first.");
        }
    }
}
