package app.controller;

import app.enums.AccountStatus;
import app.enums.UserRole;
import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.io.IOException;


public class LoginController {

    @FXML
    private RadioButton loginToggle;
    @FXML
    private RadioButton registerToggle;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField emailField;
    @FXML
    private Button loginButton;
    @FXML
    private Button registerButton;
    @FXML
    private Label messageLabel;

    private final UserRepository userRepository = new UserRepository();

    @FXML
    public void initialize() {
        ToggleGroup mode = new ToggleGroup();
        loginToggle.setToggleGroup(mode);
        registerToggle.setToggleGroup(mode);
        loginToggle.setSelected(true);

        mode.selectedToggleProperty().addListener((obs, old, selected) -> updateView());
        updateView();
    }

    private void updateView() {
        boolean register = registerToggle.isSelected();
        fullNameField.setVisible(register);
        fullNameField.setManaged(register);
        emailField.setVisible(register);
        emailField.setManaged(register);
        loginButton.setVisible(!register);
        loginButton.setManaged(!register);
        registerButton.setVisible(register);
        registerButton.setManaged(register);
        messageLabel.setText("");
    }

    @FXML
    protected void onLoginButtonClick() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        User user = userRepository.findByUsername(username);
        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            showMessage("Invalid username or password.", true);
            return;
        }
        if (user.getStatus() == AccountStatus.BLOCKED) {
            showMessage("Your account has been blocked.", true);
            return;
        }

        Session.setCurrentUser(user);
        try {
            openIndexView();
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Could not open the main view.", true);
        }
    }

    private void openIndexView() throws IOException {
        User user = Session.getCurrentUser();
        UserRole role = user.getRole();
        String fxmlFile = switch (role) {
            case PET_OWNER -> "shell/pet-owner.fxml";
            case CARETAKER -> "shell/caretaker.fxml";
            case COMPANY_MANAGER -> "shell/company-manager.fxml";
            case ADMIN -> "shell/admin.fxml";
        };
        SceneManager.switchScene(fxmlFile, prettifyRoleName(role));
    }

    private static String prettifyRoleName(UserRole role) {
        String name = role.toString().replace("_", " ");
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    @FXML
    protected void onRegisterButtonClick() {
        try {
            if (userRepository.findByUsername(usernameField.getText()) != null) {
                showMessage("Username is already taken.", true);
                return;
            }
            User user = new User(
                    usernameField.getText(),
                    fullNameField.getText(),
                    emailField.getText(),
                    PasswordHasher.hash(passwordField.getText()),
                    UserRole.PET_OWNER
            );
            userRepository.save(user);
            showMessage("Registration successful. You can now log in.", false);
            loginToggle.setSelected(true);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void showMessage(String text, boolean error) {
        messageLabel.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        messageLabel.setText(text);
    }
}
