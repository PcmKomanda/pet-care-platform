package app.controller.admin.forms;

import app.enums.UserRole;
import app.model.User;
import app.repository.UserRepository;
import app.util.PasswordHasher;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class UserFormController {

    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<UserRole> roleField;

    private final UserRepository userRepository = new UserRepository();

    private Runnable onSaved;

    /** Called after a user was saved, so the opening view can refresh itself. */
    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML public void initialize() {
        roleField.setItems(FXCollections.observableArrayList(UserRole.values()));
        roleField.getSelectionModel().select(UserRole.PET_OWNER);
        roleField.setConverter(new StringConverter<>() {
            @Override
            public String toString(UserRole role) {
                return role == null ? "" : role.toString().replace('_', ' ').toLowerCase();
            }

            @Override
            public UserRole fromString(String text) {
                return UserRole.valueOf(text.replace(' ', '_').toUpperCase());
            }
        });
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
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

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("User was not saved");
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
