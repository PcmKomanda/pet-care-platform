package app.controller.shell;

import app.controller.SettingsController;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;

public abstract class RoleShellController {

    @FXML
    protected Label signedInLabel;

    @FXML
    public void initialize() {
        refreshSignedInLabel();
    }

    protected void bindSectionTab(Tab tab, String fxmlFile) {
        bindSectionTab(tab, () -> SceneManager.loadView(fxmlFile));
    }

    protected void bindSettingsTab(Tab tab) {
        bindSectionTab(tab, () -> {
            FXMLLoader loader = SceneManager.loaderFor("settings.fxml");
            Parent root = loader.load();
            loader.<SettingsController>getController().setOnProfileSaved(this::refreshSignedInLabel);
            return root;
        });
    }

    protected void bindSectionTab(Tab tab, SectionLoader loader) {
        tab.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                loadTabContent(tab, loader);
            }
        });
        if (tab.isSelected() && !tab.isDisable()) {
            loadTabContent(tab, loader);
        }
    }

    @FunctionalInterface
    protected interface SectionLoader {
        Parent load() throws IOException;
    }

    private void loadTabContent(Tab tab, SectionLoader loader) {
        try {
            StackPane pane = new StackPane(loader.load());
            pane.setPadding(new Insets(20.0));
            tab.setContent(pane);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void refreshSignedInLabel() {
        if (signedInLabel != null) {
            signedInLabel.setText("Signed in as: " + Session.requireUser().getFullName());
        }
    }

    @FXML
    protected void onLogout() throws IOException {
        Session.clear();
        SceneManager.switchScene("login.fxml", "Login");
    }
}
