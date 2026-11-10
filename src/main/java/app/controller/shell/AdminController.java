package app.controller.shell;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

public class AdminController extends RoleShellController {

    @FXML
    private Tab usersTab;
    @FXML
    private Tab companiesTab;
    @FXML
    private Tab servicesTab;
    @FXML
    private Tab reservationsTab;
    @FXML
    private Tab reviewsTab;
    @FXML
    private Tab commentsTab;
    @FXML
    private Tab settingsTab;

    @FXML
    @Override
    public void initialize() {
        super.initialize();
        bindSectionTab(usersTab, "admin/views/users.fxml");
        bindSectionTab(companiesTab, "admin/views/companies.fxml");
        bindSectionTab(servicesTab, "admin/views/services.fxml");
        bindSectionTab(reservationsTab, "admin/views/reservations.fxml");
        bindSectionTab(reviewsTab, "admin/views/reviews.fxml");
        bindSectionTab(commentsTab, "admin/views/comments.fxml");
        bindSettingsTab(settingsTab);
    }
}
