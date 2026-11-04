package app.controller.shell;

import app.util.SceneManager;
import javafx.fxml.FXML;

import java.io.IOException;

public class PetOwnerController extends RoleShellController {

    @FXML
    protected void onMyPetsClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("pet-owner/views/my-pets.fxml"));
    }

    @FXML
    protected void onCompaniesClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("pet-owner/views/companies.fxml"));
    }

    @FXML
    protected void onSearchServicesClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("pet-owner/views/search-services.fxml"));
    }

    @FXML
    protected void onReservationsClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("pet-owner/views/my-reservations.fxml"));
    }

    @FXML
    protected void onMessagesClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("common/messages.fxml"));
    }

    @FXML
    protected void onReviewsClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("pet-owner/views/reviews.fxml"));
    }
}
