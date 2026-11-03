package app.controller.shell;

import app.controller.SettingsController;
import app.model.User;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**
 * Base controller for the role shell views (sidebar + content area).
 * Implemented sections load their sub-view via {@link #showSection(String)};
 * sections without a screen yet fall back to {@link #showPlaceholder(String)}.
 */
public abstract class RoleShellController {

    @FXML
    protected StackPane contentPane;
    @FXML
    protected Label sectionLabel;
    @FXML
    protected Label signedInLabel;

    @FXML
    public void initialize() {
        refreshSignedInLabel();
    }

    protected void showSection(String fxmlFile) throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView(fxmlFile));
    }

    protected void showPlaceholder(String section) {
        contentPane.getChildren().setAll(sectionLabel);
        sectionLabel.setText(section);
    }

    @FXML
    protected void onSettingsClick() throws IOException {
        FXMLLoader loader = SceneManager.loaderFor("settings.fxml");
        Parent root = loader.load();
        loader.<SettingsController>getController().setOnProfileSaved(this::refreshSignedInLabel);
        contentPane.getChildren().setAll(root);
    }

    private void refreshSignedInLabel() {
        User user = Session.getCurrentUser();
        if (user != null && signedInLabel != null) {
            signedInLabel.setText("Signed in as: " + user.getFullName());
        }
    }

    @FXML
    protected void onLogout() throws IOException {
        Session.clear();
        SceneManager.switchScene("login.fxml", "Login");
    }
}
