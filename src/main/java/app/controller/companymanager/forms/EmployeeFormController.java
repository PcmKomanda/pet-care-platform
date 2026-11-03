package app.controller.companymanager.forms;

import app.enums.AccountStatus;
import app.enums.UserRole;
import app.model.Company;
import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Add/Edit employee dialog of the company manager shell. An employee is a
 * CARETAKER account whose employer is the manager's company - the role and
 * company are fixed and not editable in the form.
 */
public class EmployeeFormController {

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
    private Runnable onSaved;

    /** The company the new employee belongs to; must be set before the dialog is shown. */
    public void setCompany(Company company) {
        this.company = company;
    }

    /** Called after an employee was saved, so the opening view can refresh itself. */
    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    /** Switches the dialog into edit mode and pre-fills the form with the employee's data. */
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
        try {
            if (editTarget == null) {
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
            } else {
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

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Employee was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
