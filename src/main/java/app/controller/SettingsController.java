package app.controller;

import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import app.util.InlineMessage;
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
        User user = Session.requireUser();
        usernameLabel.setText("Signed in as: " + user.getUsername());
        fullNameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
    }

    @FXML
    protected void onSaveProfileClick() {
        User user = Session.requireUser();
        try {
            user.updateProfile(fullNameField.getText(), emailField.getText());
            userRepository.update(user);
            InlineMessage.show(profileMessageLabel, "Profile saved.", false);
            if (onProfileSaved != null) {
                onProfileSaved.run();
            }
        } catch (IllegalArgumentException e) {
            InlineMessage.show(profileMessageLabel, e.getMessage(), true);
        }
    }

    @FXML
    protected void onChangePasswordClick() {
        String newPassword = newPasswordField.getText();
        if (newPassword.isBlank()) {
            InlineMessage.show(passwordMessageLabel, "Password cannot be empty.", true);
            return;
        }
        if (!newPassword.equals(confirmPasswordField.getText())) {
            InlineMessage.show(passwordMessageLabel, "Passwords do not match.", true);
            return;
        }

        User user = Session.requireUser();
        try {
            user.changePassword(PasswordHasher.hash(newPassword));
            userRepository.update(user);
            newPasswordField.clear();
            confirmPasswordField.clear();
            InlineMessage.show(passwordMessageLabel, "Password changed.", false);
        } catch (IllegalArgumentException e) {
            InlineMessage.show(passwordMessageLabel, e.getMessage(), true);
        }
    }
}
