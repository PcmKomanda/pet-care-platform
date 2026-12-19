package app.controller.companymanager.forms;

import app.controller.common.FormController;
import app.enums.AccountStatus;
import app.enums.UserRole;
import app.model.Company;
import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class EmployeeFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private Label passwordHintLabel;
    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<AccountStatus> statusField;

    private final UserRepository userRepository = new UserRepository();

    private Company company;
    private User editTarget;

    public void setCompany(Company company) {
        this.company = company;
    }

    public void setEditTarget(User user) {
        this.editTarget = user;
        formTitleLabel.setText("Edit employee");
        usernameField.setText(user.getUsername());
        usernameField.setDisable(true);
        fullNameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
        statusField.getSelectionModel().select(user.getStatus());
        passwordHintLabel.setText("Leave the password empty to keep the current one.");
    }

    @FXML public void initialize() {
        statusField.getItems().addAll(AccountStatus.values());
        statusField.getSelectionModel().selectFirst();
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            if (editTarget == null) {
                createUser();
            } else {
                updateUser();
            }
        }, "Employee was not saved");
    }

    private void createUser() {
        if (userRepository.findByUsername(usernameField.getText()) != null) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (passwordField.getText() == null || passwordField.getText().isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        User user = new User(
                usernameField.getText(),
                fullNameField.getText(),
                emailField.getText(),
                PasswordHasher.hash(passwordField.getText()),
                UserRole.CARETAKER);
        if (statusField.getSelectionModel().getSelectedItem() == AccountStatus.BLOCKED) {
            user.blockAccount();
        }
        user.setEmployerCompany(company);
        userRepository.save(user);
    }

    private void updateUser() {
        editTarget.updateProfile(fullNameField.getText(), emailField.getText());
        if (statusField.getSelectionModel().getSelectedItem() == AccountStatus.BLOCKED) {
            editTarget.blockAccount();
        } else {
            editTarget.unblockAccount();
        }
        if (passwordField.getText() != null && !passwordField.getText().isBlank()) {
            editTarget.changePassword(PasswordHasher.hash(passwordField.getText()));
        }
        userRepository.update(editTarget);
    }
}
