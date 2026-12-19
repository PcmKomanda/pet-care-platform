package app.controller.shell;

import app.controller.SettingsController;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;

public abstract class RoleShellController {

    @FXML
    protected TabPane tabPane;
    @FXML
    protected StackPane sharedPane;
    @FXML
    protected Button backButton;
    @FXML
    protected Label signedInLabel;

    @FXML
    public void initialize() {
        refreshSignedInLabel();
    }

    protected void bindSectionTab(Tab tab, String fxmlFile) {
        bindSectionTab(tab, () -> SceneManager.loadView(fxmlFile));
    }

    protected void bindSectionTab(Tab tab, SectionLoader loader) {
        tab.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                loadTabContent(tab, loader);
                showSectionTabs();
            }
        });
        if (tab.isSelected() && !tab.isDisable()) {
            loadTabContent(tab, loader);
        }
    }

    @FXML
    protected void onSettingsClick() {
        showSharedView(() -> {
            FXMLLoader loader = SceneManager.loaderFor("settings.fxml");
            Parent root = loader.load();
            loader.<SettingsController>getController().setOnProfileSaved(this::refreshSignedInLabel);
            return root;
        });
    }

    @FXML
    protected void onMessagesClick() {
        showSharedView(() -> SceneManager.loadView("common/messages.fxml"));
    }

    @FXML
    protected void onMyCompanyClick() {
        showSharedView(() -> SceneManager.loadView("common/my-company.fxml"));
    }

    protected void showSharedView(SectionLoader loader) {
        try {
            sharedPane.getChildren().setAll(wrap(loader.load()));
            sharedPane.setVisible(true);
            sharedPane.setManaged(true);
            tabPane.setVisible(false);
            tabPane.setManaged(false);
            backButton.setVisible(true);
            backButton.setManaged(true);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @FXML
    protected void onBackClick() {
        showSectionTabs();
    }

    private void showSectionTabs() {
        tabPane.setVisible(true);
        tabPane.setManaged(true);
        sharedPane.setVisible(false);
        sharedPane.setManaged(false);
        backButton.setVisible(false);
        backButton.setManaged(false);
    }

    private void loadTabContent(Tab tab, SectionLoader loader) {
        try {
            tab.setContent(wrap(loader.load()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private StackPane wrap(Parent view) {
        StackPane pane = new StackPane(view);
        pane.setPadding(new Insets(20.0));
        return pane;
    }

    @FunctionalInterface
    protected interface SectionLoader {
        Parent load() throws IOException;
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
