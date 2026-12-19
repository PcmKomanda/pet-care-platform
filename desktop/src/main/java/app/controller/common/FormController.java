package app.controller.common;

import app.util.Alerts;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;

public abstract class FormController {

    private Runnable onSaved;

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    protected void save(ActionEvent event, Runnable persist, String errorHeader) {
        Alerts.guarded(errorHeader, () -> {
            persist.run();
            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        });
    }

    @FXML
    protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    protected void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
