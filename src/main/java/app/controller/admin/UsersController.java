package app.controller.admin;

import app.controller.admin.forms.UserFormController;
import app.enums.AccountStatus;
import app.enums.UserRole;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;

public class UsersController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, UserRole> roleColumn;
    @FXML private TableColumn<User, AccountStatus> statusColumn;
    @FXML private Button blockButton;
    @FXML private Button deleteButton;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilter;
    @FXML private ComboBox<String> statusFilter;

    private static final String ALL = "All";

    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();
    private final ObservableList<User> users = FXCollections.observableArrayList();
    private final FilteredList<User> visibleUsers = new FilteredList<>(users, user -> true);
//
//    private static final StringConverter<UserRole> ROLE_CONVERTER = new StringConverter<>() {
//        @Override
//        public String toString(UserRole role) {
//            return role == null ? "" : role.toString().replace('_', ' ').toLowerCase();
//        }
//
//        @Override
//        public UserRole fromString(String text) {
//            return UserRole.valueOf(text.replace(' ', '_').toUpperCase());
//        }
//    };

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        usersTable.setEditable(true);
        makeTextColumnEditable(fullNameColumn,
                (user, value) -> user.updateProfile(value, user.getEmail()));
        makeTextColumnEditable(emailColumn,
                (user, value) -> user.updateProfile(user.getFullName(), value));
        makeRoleColumnEditable();
        makeStatusColumnEditable();

        usersTable.setItems(visibleUsers);
        setupFilters();

        reloadUsers();
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> {
            blockButton.setDisable(user == null);
            deleteButton.setDisable(user == null);
            boolean blockedSelected = user != null && user.getStatus() == AccountStatus.BLOCKED;
            blockButton.setText(blockedSelected ? "Unblock selected user" : "Block selected user");
        });
    }

    private void setupFilters() {
        roleFilter.getItems().add(ALL);
        for (UserRole role : UserRole.values()) {
            roleFilter.getItems().add(role.toString());
        }
        roleFilter.getSelectionModel().selectFirst();

        statusFilter.getItems().add(ALL);
        for (AccountStatus status : AccountStatus.values()) {
            statusFilter.getItems().add(status.toString());
        }
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        roleFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        UserRole role = selectedRole();
        AccountStatus status = selectedStatus();
        visibleUsers.setPredicate(user ->
                (query.isEmpty() || searchText(user).contains(query))
                        && (role == null || user.getRole() == role)
                        && (status == null || user.getStatus() == status));
    }

    private UserRole selectedRole() {
        String value = roleFilter.getValue();
        return ALL.equals(value) ? null : UserRole.valueOf(value);
    }

    private AccountStatus selectedStatus() {
        String value = statusFilter.getValue();
        return ALL.equals(value) ? null : AccountStatus.valueOf(value);
    }

    private static String searchText(User user) {
        return String.join(" ",
                user.getUsername(),
                user.getFullName(),
                user.getEmail());
    }

    private void reloadUsers() {
        users.setAll(userRepository.findAll());
    }

    @FXML protected void onAddClick() throws IOException {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        UserFormController form = SceneManager.switchScene(stage, "admin/forms/user.fxml", "Add user");
        form.setOnSaved(this::reloadUsers);
        stage.showAndWait();
    }

    private void makeTextColumnEditable(TableColumn<User, String> column, EditSetter setter) {
        column.setCellFactory(TextFieldTableCell.forTableColumn());
        column.setOnEditCommit(event -> commitEdit(event.getRowValue(),
                () -> setter.set(event.getRowValue(), event.getNewValue())));
    }

    private void makeRoleColumnEditable() {
        roleColumn.setCellFactory(ComboBoxTableCell.forTableColumn(UserRole.values()));
        roleColumn.setOnEditCommit(event -> commitEdit(event.getRowValue(),
                () -> event.getRowValue().changeRole(event.getNewValue())));
    }

    private void makeStatusColumnEditable() {
        statusColumn.setCellFactory(ComboBoxTableCell.forTableColumn(AccountStatus.values()));
        statusColumn.setOnEditCommit(event -> commitEdit(event.getRowValue(), () -> {
            if (event.getNewValue() == AccountStatus.BLOCKED) {
                event.getRowValue().blockAccount();
            } else {
                event.getRowValue().unblockAccount();
            }
        }));
    }

    private void commitEdit(User user, Runnable mutation) {
        try {
            mutation.run();
            userRepository.update(user);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Change rejected");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
        usersTable.refresh();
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

        User current = Session.getCurrentUser();
        if (current != null && current.getId() == selected.getId()) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setHeaderText("Delete rejected");
            warning.setContentText("You cannot delete the account you are signed in with.");
            warning.showAndWait();
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete user");
        confirmation.setContentText("Delete user \"" + selected.getUsername()
                + "\"? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            // If the user manages a company, detach him from it first - otherwise
            // the company's FK constraint blocks the delete.
            companyRepository.removeManager(selected);
            userRepository.delete(selected);
            reloadUsers();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("User was not deleted");
            error.setContentText("The user still has linked records (pets, reservations, "
                    + "reviews, comments or messages) that must be removed first.");
            error.showAndWait();
        }
    }

    @FunctionalInterface
    private interface EditSetter {
        void set(User user, String value);
    }
}
