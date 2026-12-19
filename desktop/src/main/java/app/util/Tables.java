package app.util;

import javafx.scene.control.Button;
import javafx.scene.control.TableView;

public final class Tables {

    private Tables() {
    }

    public static void bindSelection(TableView<?> table, Button... buttons) {
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            for (Button button : buttons) {
                button.setDisable(selected == null);
            }
        });
    }
}
