package app.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public final class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {
    }

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static <T> T switchScene(String fxmlFile, String title) throws IOException {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage has not been set.");
        }
        return switchScene(primaryStage, fxmlFile, title);
    }

    public static <T> T switchScene(Stage stage, String fxmlFile, String title) throws IOException {
        FXMLLoader loader = loaderFor(fxmlFile);
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.sizeToScene();
        return loader.getController();
    }

    public static <T> T showModal(String fxmlFile, String title, Consumer<T> configurator)
            throws IOException {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        T controller = switchScene(stage, fxmlFile, title);
        if (configurator != null) {
            configurator.accept(controller);
        }
        stage.showAndWait();
        return controller;
    }

    public static Parent loadView(String fxmlFile) throws IOException {
        return loaderFor(fxmlFile).load();
    }

    public static FXMLLoader loaderFor(String fxmlFile) {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(SceneManager.class.getResource("/app/" + fxmlFile));
        return loader;
    }
}
