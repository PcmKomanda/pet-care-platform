package app.controller.shell;

import app.controller.companymanager.CompanySettingsController;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

public class CompanyManagerController extends RoleShellController {

    @FXML
    private Label managedCompanyLabel;
    @FXML
    private Button servicesButton;
    @FXML
    private Button employeesButton;
    @FXML
    private Button calendarButton;
    @FXML
    private Button reservationsButton;
    @FXML
    private Button messagesButton;
    @FXML
    private Button reviewsButton;
    @FXML
    private Button companySettingsButton;

    @FXML
    @Override
    public void initialize() {
        super.initialize();
        refreshManagedCompanyLabel();
    }

    private void refreshManagedCompanyLabel() {
        User user = Session.getCurrentUser();
        if (user == null || managedCompanyLabel == null) {
            return;
        }
        Company company = new CompanyRepository().findByManager(user);
        managedCompanyLabel.setText(company != null
                ? "Managing: " + company.getName()
                : "Managing: no company");

        // Without a company there is nothing to manage - disable every
        // company-dependent section (profile settings and logout stay available).
        boolean hasCompany = company != null;
        servicesButton.setDisable(!hasCompany);
        employeesButton.setDisable(!hasCompany);
        calendarButton.setDisable(!hasCompany);
        reservationsButton.setDisable(!hasCompany);
        messagesButton.setDisable(!hasCompany);
        reviewsButton.setDisable(!hasCompany);
        companySettingsButton.setDisable(!hasCompany);
    }

    @FXML
    protected void onServicesClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("company-manager/views/services.fxml"));
    }

    @FXML
    protected void onEmployeesClick() throws IOException {
        contentPane.getChildren().setAll(SceneManager.loadView("company-manager/views/employees.fxml"));
    }

    @FXML
    protected void onCalendarClick() {
        showPlaceholder("Calendar");
    }

    @FXML
    protected void onReservationsClick() {
        showPlaceholder("Reservations");
    }

    @FXML
    protected void onMessagesClick() {
        showPlaceholder("Messages");
    }

    @FXML
    protected void onReviewsClick() {
        showPlaceholder("Reviews");
    }

    @FXML
    protected void onCompanySettingsClick() throws IOException {
        FXMLLoader loader = SceneManager.loaderFor("company-manager/views/company-settings.fxml");
        Parent root = loader.load();
        loader.<CompanySettingsController>getController().setOnSaved(this::refreshManagedCompanyLabel);
        contentPane.getChildren().setAll(root);
    }
}
