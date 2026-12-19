package app.controller.admin;

import app.controller.admin.forms.UserFormController;
import app.enums.AccountStatus;
import app.enums.UserRole;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import app.util.Alerts;
import app.util.SceneManager;
import app.util.Session;
import app.util.TableEditing;
import app.util.TableFilters;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.io.IOException;

public class UsersController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, Company> companyColumn;
    @FXML private TableColumn<User, UserRole> roleColumn;
    @FXML private TableColumn<User, AccountStatus> statusColumn;
    @FXML private Button blockButton;
    @FXML private Button deleteButton;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilter;
    @FXML private ComboBox<String> statusFilter;

    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<User> users = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        companyColumn.setCellValueFactory(new PropertyValueFactory<>("employerCompany"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        usersTable.setEditable(true);
        TableEditing.editableText(fullNameColumn, userRepository,
                (user, value) -> user.updateProfile(value, user.getEmail()));
        TableEditing.editableText(emailColumn, userRepository,
                (user, value) -> user.updateProfile(user.getFullName(), value));
        companyColumn.setCellFactory(ComboBoxTableCell.forTableColumn(new StringConverter<>() {
            @Override
            public String toString(Company company) {
                return company == null ? "" : company.getName();
            }

            @Override
            public Company fromString(String text) {
                return null;
            }
        }, companyRepository.findAll().toArray(new Company[0])));
        companyColumn.setOnEditCommit(this::onCompanyEditCommit);
        TableEditing.editableComboBox(roleColumn, userRepository, User::changeRole, UserRole.values());
        TableEditing.editableComboBox(statusColumn, userRepository, (user, status) -> {
            if (status == AccountStatus.BLOCKED) {
                user.blockAccount();
            } else {
                user.unblockAccount();
            }
        }, AccountStatus.values());

        TableFilters.install(searchField, usersTable, users, UsersController::searchText)
                .addEnumFilter(roleFilter, UserRole.class, (user, role) -> user.getRole() == role)
                .addEnumFilter(statusFilter, AccountStatus.class,
                        (user, status) -> user.getStatus() == status);

        reloadUsers();
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> {
            blockButton.setDisable(user == null);
            deleteButton.setDisable(user == null);
            boolean blockedSelected = user != null && user.getStatus() == AccountStatus.BLOCKED;
            blockButton.setText(blockedSelected ? "Unblock selected user" : "Block selected user");
        });
    }

    private static String searchText(User user) {
        Company employer = user.getEmployerCompany();
        return String.join(" ",
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                employer == null ? "" : employer.getName());
    }

    private void reloadUsers() {
        users.setAll(userRepository.findAllWithEmployerCompany());
    }

    private void onCompanyEditCommit(TableColumn.CellEditEvent<User, Company> event) {
        try {
            userRepository.updateEmployerCompany(event.getRowValue(), event.getNewValue());
        } catch (RuntimeException e) {
            Alerts.error("Change rejected", e.getMessage());
        }
        reloadUsers();
    }

    @FXML protected void onAddClick() throws IOException {
        SceneManager.showModal("admin/forms/user.fxml", "Add user",
                (UserFormController form) -> form.setOnSaved(this::reloadUsers));
    }

    @FXML protected void onBlockClick() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (selected.getStatus() == AccountStatus.BLOCKED) {
            selected.unblockAccount();
        } else {
            selected.blockAccount();
        }
        userRepository.update(selected);
        usersTable.refresh();
    }

    @FXML protected void onDeleteClick() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (Session.requireUser().getId() == selected.getId()) {
            Alerts.warning("Delete rejected",
                    "You cannot delete the account you are signed in with.");
            return;
        }

        if (!Alerts.confirm("Delete user", "Delete user \"" + selected.getUsername()
                + "\"? This cannot be undone.")) {
            return;
        }

        try {
            companyRepository.removeManager(selected);
            userRepository.delete(selected);
            reloadUsers();
        } catch (RuntimeException e) {
            Alerts.error("User was not deleted", "The user still has linked records (pets, "
                    + "reservations, reviews, comments or messages) that must be removed first.");
        }
    }
}
