package app.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Central place for switching scenes and loading sub-views.
 * FXML files live in the "app" resources package and are referenced by file name,
 * e.g. {@code SceneManager.switchScene("login.fxml", "Login")}.
 */
public final class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {
    }

    /** Called once at application startup; all default scene switches target this stage. */
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    /**
     * Replaces the scene of the primary stage, sizes the stage to the view and sets its title.
     *
     * @return the controller of the newly loaded view
     */
    public static <T> T switchScene(String fxmlFile, String title) throws IOException {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage has not been set.");
        }
        return switchScene(primaryStage, fxmlFile, title);
    }

    /**
     * Replaces the scene of the given stage. Used for secondary windows (dialogs, pop-ups).
     *
     * @return the controller of the newly loaded view
     */
    public static <T> T switchScene(Stage stage, String fxmlFile, String title) throws IOException {
        FXMLLoader loader = loaderFor(fxmlFile);
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.sizeToScene();
        return loader.getController();
    }

    /**
     * Loads a view without attaching it to a scene. Used to swap the content area
     * of a shell view (e.g. the center of a BorderPane).
     *
     * @return the root node of the loaded view
     */
    public static Parent loadView(String fxmlFile) throws IOException {
        return loaderFor(fxmlFile).load();
    }

    public static FXMLLoader loaderFor(String fxmlFile) {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(SceneManager.class.getResource("/app/" + fxmlFile));
        return loader;
    }
}
