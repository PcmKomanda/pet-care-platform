package app.controller.shell;

import app.util.SceneManager;
import javafx.fxml.FXML;

import java.io.IOException;

public class CaretakerController extends RoleShellController {

    @FXML
    protected void onCompanyClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("common/my-company.fxml"));
    }

    @FXML
    protected void onScheduleClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("caretaker/views/my-schedule.fxml"));
    }

    @FXML
    protected void onReservationsClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("caretaker/views/assigned-reservations.fxml"));
    }

    @FXML
    protected void onMessagesClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("common/messages.fxml"));
    }
}
