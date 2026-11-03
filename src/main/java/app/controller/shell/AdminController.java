package app.controller.shell;

import javafx.fxml.FXML;

import java.io.IOException;

public class AdminController extends RoleShellController {

    @FXML
    protected void onUsersClick() throws IOException {
        showSection("admin/views/users.fxml");
    }

    @FXML
    protected void onCompaniesClick() throws IOException {
        showSection("admin/views/companies.fxml");
    }

    @FXML
    protected void onServicesClick() throws IOException {
        showSection("admin/views/services.fxml");
    }

    @FXML
    protected void onReservationsClick() throws IOException {
        showSection("admin/views/reservations.fxml");
    }

    @FXML
    protected void onReviewsClick() throws IOException {
        showSection("admin/views/reviews.fxml");
    }

    @FXML
    protected void onCommentsClick() throws IOException {
        showSection("admin/views/comments.fxml");
    }
}
