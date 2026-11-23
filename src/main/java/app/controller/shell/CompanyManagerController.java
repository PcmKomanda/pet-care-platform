package app.controller.shell;

import app.controller.companymanager.CompanySettingsController;
import app.model.Company;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;

import java.util.List;

public class CompanyManagerController extends RoleShellController {

    @FXML
    private Label managedCompanyLabel;
    @FXML
    private Button messagesButton;
    @FXML
    private Button myCompanyButton;
    @FXML
    private Tab servicesTab;
    @FXML
    private Tab employeesTab;
    @FXML
    private Tab timeSlotsTab;
    @FXML
    private Tab calendarTab;
    @FXML
    private Tab reservationsTab;
    @FXML
    private Tab reviewsTab;
    @FXML
    private Tab companySettingsTab;

    @FXML
    @Override
    public void initialize() {
        super.initialize();
        refreshManagedCompanyLabel();
        bindSectionTab(servicesTab, "company-manager/views/services.fxml");
        bindSectionTab(employeesTab, "company-manager/views/employees.fxml");
        bindSectionTab(timeSlotsTab, "company-manager/views/time-slots.fxml");
        bindSectionTab(calendarTab, "company-manager/views/schedule.fxml");
        bindSectionTab(reservationsTab, "company-manager/views/reservations.fxml");
        bindSectionTab(reviewsTab, "company-manager/views/reviews.fxml");
        bindSectionTab(companySettingsTab, () -> {
            FXMLLoader loader = SceneManager.loaderFor("company-manager/views/company-settings.fxml");
            Parent root = loader.load();
            loader.<CompanySettingsController>getController().setOnSaved(this::refreshManagedCompanyLabel);
            return root;
        });
    }

    private void refreshManagedCompanyLabel() {
        Company company = new CompanyRepository().findByManager(Session.requireUser());
        managedCompanyLabel.setText(company != null
                ? "Managing: " + company.getName()
                : "Managing: no company");

        List<Tab> companyTabs = List.of(servicesTab, employeesTab, timeSlotsTab, calendarTab,
                reservationsTab, reviewsTab, companySettingsTab);
        companyTabs.forEach(tab -> tab.setDisable(company == null));
        messagesButton.setDisable(company == null);
        myCompanyButton.setDisable(company == null);

        Tab selected = tabPane.getSelectionModel().getSelectedItem();
        if (selected != null && selected.isDisable()) {
            onSettingsClick();
        }
    }
}
