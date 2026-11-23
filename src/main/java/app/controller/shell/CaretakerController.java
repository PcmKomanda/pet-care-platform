package app.controller.shell;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

public class CaretakerController extends RoleShellController {

    @FXML
    private Tab scheduleTab;
    @FXML
    private Tab reservationsTab;

    @FXML
    @Override
    public void initialize() {
        super.initialize();
        bindSectionTab(scheduleTab, "caretaker/views/my-schedule.fxml");
        bindSectionTab(reservationsTab, "caretaker/views/assigned-reservations.fxml");
    }
}
