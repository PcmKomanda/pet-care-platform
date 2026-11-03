package app.controller;

import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SettingsController {

    @FXML
    private Label usernameLabel;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField emailField;
    @FXML
    private Label profileMessageLabel;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Label passwordMessageLabel;

    private final UserRepository userRepository = new UserRepository();

    private Runnable onProfileSaved;

    public void setOnProfileSaved(Runnable onProfileSaved) {
        this.onProfileSaved = onProfileSaved;
    }

    @FXML
    public void initialize() {
        User user = Session.getCurrentUser();
        usernameLabel.setText("Signed in as: " + user.getUsername());
        fullNameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
    }

    @FXML
    protected void onSaveProfileClick() {
        User user = Session.getCurrentUser();
        try {
            user.updateProfile(fullNameField.getText(), emailField.getText());
            userRepository.update(user);
            showProfileMessage("Profile saved.", false);
            if (onProfileSaved != null) {
                onProfileSaved.run();
            }
        } catch (IllegalArgumentException e) {
            showProfileMessage(e.getMessage(), true);
        }
    }

    @FXML
    protected void onChangePasswordClick() {
        String newPassword = newPasswordField.getText();
        if (newPassword.isBlank()) {
            showPasswordMessage("Password cannot be empty.", true);
            return;
        }
        if (!newPassword.equals(confirmPasswordField.getText())) {
            showPasswordMessage("Passwords do not match.", true);
            return;
        }

        User user = Session.getCurrentUser();
        try {
            user.changePassword(PasswordHasher.hash(newPassword));
            userRepository.update(user);
            newPasswordField.clear();
            confirmPasswordField.clear();
            showPasswordMessage("Password changed.", false);
        } catch (IllegalArgumentException e) {
            showPasswordMessage(e.getMessage(), true);
        }
    }

    private void showProfileMessage(String text, boolean error) {
        profileMessageLabel.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        profileMessageLabel.setText(text);
    }

    private void showPasswordMessage(String text, boolean error) {
        passwordMessageLabel.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        passwordMessageLabel.setText(text);
    }
}
