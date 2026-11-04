package app.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public final class Alerts {

    private Alerts() {
    }

    public static void error(String header, String content) {
        show(Alert.AlertType.ERROR, header, content);
    }

    public static void warning(String header, String content) {
        show(Alert.AlertType.WARNING, header, content);
    }

    public static void information(String header, String content) {
        show(Alert.AlertType.INFORMATION, header, content);
    }

    public static boolean confirm(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public static void guarded(String errorHeader, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            error(errorHeader, e.getMessage());
        }
    }

    public static String promptRequired(String header, String content, String emptyError) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText(header);
        dialog.setContentText(content);
        while (true) {
            Optional<String> result = dialog.showAndWait();
            if (result.isEmpty()) {
                return null;
            }
            String value = result.get().trim();
            if (!value.isEmpty()) {
                return value;
            }
            error(header, emptyError);
        }
    }

    private static void show(Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
