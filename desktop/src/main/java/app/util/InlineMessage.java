package app.util;

import javafx.scene.control.Label;

public final class InlineMessage {

    private InlineMessage() {
    }

    public static void show(Label label, String text, boolean error) {
        label.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        label.setText(text);
    }
}
