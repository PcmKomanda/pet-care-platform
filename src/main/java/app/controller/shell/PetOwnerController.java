package app.controller.shell;

import javafx.fxml.FXML;

public class PetOwnerController extends RoleShellController {

    @FXML
    protected void onMyPetsClick() {
        showPlaceholder("My pets");
    }

    @FXML
    protected void onSearchServicesClick() {
        showPlaceholder("Search services");
    }

    @FXML
    protected void onReservationsClick() {
        showPlaceholder("My reservations");
    }

    @FXML
    protected void onMessagesClick() {
        showPlaceholder("Messages");
    }

    @FXML
    protected void onReviewsClick() {
        showPlaceholder("Reviews");
    }
}
