package app.controller.admin.forms;

import app.controller.common.FormController;
import app.enums.UserRole;
import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class UserFormController extends FormController {

    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<UserRole> roleField;

    private final UserRepository userRepository = new UserRepository();

    @FXML public void initialize() {
        roleField.setItems(FXCollections.observableArrayList(UserRole.values()));
        roleField.getSelectionModel().select(UserRole.PET_OWNER);
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            if (userRepository.findByUsername(usernameField.getText()) != null) {
                throw new IllegalArgumentException("Username is already taken.");
            }
            User user = new User(
                    usernameField.getText(),
                    fullNameField.getText(),
                    emailField.getText(),
                    PasswordHasher.hash(passwordField.getText()),
                    roleField.getSelectionModel().getSelectedItem()
            );
            userRepository.save(user);
        }, "User was not saved");
    }
}
