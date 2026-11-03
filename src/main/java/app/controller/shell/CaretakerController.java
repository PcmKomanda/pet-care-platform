package app.controller.shell;

import javafx.fxml.FXML;

public class CaretakerController extends RoleShellController {

    @FXML
    protected void onScheduleClick() {
        showPlaceholder("My schedule");
    }

    @FXML
    protected void onReservationsClick() {
        showPlaceholder("Assigned reservations");
    }

    @FXML
    protected void onMessagesClick() {
        showPlaceholder("Messages");
    }
}
