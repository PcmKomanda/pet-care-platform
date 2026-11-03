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
            JpaUtil.startDatabase();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database unavailable");
            alert.setHeaderText("Could not connect to the database");
            alert.setContentText(e.getMessage());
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
