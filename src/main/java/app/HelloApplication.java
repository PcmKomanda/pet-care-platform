package app;

import app.util.JpaUtil;
import app.util.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        try {
            JpaUtil.getFactory();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database unavailable");
            alert.setHeaderText("Could not connect to the database");
            alert.setContentText("Start MySQL first ('docker compose up -d' or the XAMPP control panel), then run the app again.");
            alert.showAndWait();
            Platform.exit();
            return;
        }

        SceneManager.setPrimaryStage(stage);
        SceneManager.switchScene("login.fxml", "Login");
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.shutdown();
    }
}
