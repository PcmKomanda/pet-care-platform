package app.controller.shell;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

public class PetOwnerController extends RoleShellController {

    @FXML
    private Tab myPetsTab;
    @FXML
    private Tab companiesTab;
    @FXML
    private Tab searchServicesTab;
    @FXML
    private Tab reservationsTab;
    @FXML
    private Tab reviewsTab;

    @FXML
    @Override
    public void initialize() {
        super.initialize();
        bindSectionTab(myPetsTab, "pet-owner/views/my-pets.fxml");
        bindSectionTab(companiesTab, "pet-owner/views/companies.fxml");
        bindSectionTab(searchServicesTab, "pet-owner/views/search-services.fxml");
        bindSectionTab(reservationsTab, "pet-owner/views/my-reservations.fxml");
        bindSectionTab(reviewsTab, "pet-owner/views/reviews.fxml");
    }
}
