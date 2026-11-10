package app.controller.shell;

import app.controller.companymanager.CompanySettingsController;
import app.model.Company;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import java.util.List;

public class CompanyManagerController extends RoleShellController {

    @FXML
    private TabPane tabPane;
    @FXML
    private Label managedCompanyLabel;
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
    private Tab messagesTab;
    @FXML
    private Tab reviewsTab;
    @FXML
    private Tab myCompanyTab;
    @FXML
    private Tab companySettingsTab;
    @FXML
    private Tab settingsTab;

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
        bindSectionTab(messagesTab, "common/messages.fxml");
        bindSectionTab(reviewsTab, "company-manager/views/reviews.fxml");
        bindSectionTab(myCompanyTab, "common/my-company.fxml");
        bindSectionTab(companySettingsTab, () -> {
            FXMLLoader loader = SceneManager.loaderFor("company-manager/views/company-settings.fxml");
            Parent root = loader.load();
            loader.<CompanySettingsController>getController().setOnSaved(this::refreshManagedCompanyLabel);
            return root;
        });
        bindSettingsTab(settingsTab);
    }

    private void refreshManagedCompanyLabel() {
        Company company = new CompanyRepository().findByManager(Session.requireUser());
        managedCompanyLabel.setText(company != null
                ? "Managing: " + company.getName()
                : "Managing: no company");

        List<Tab> companyTabs = List.of(servicesTab, employeesTab, timeSlotsTab, calendarTab,
                reservationsTab, messagesTab, reviewsTab, myCompanyTab, companySettingsTab);
        companyTabs.forEach(tab -> tab.setDisable(company == null));

        Tab selected = tabPane.getSelectionModel().getSelectedItem();
        if (selected != null && selected.isDisable()) {
            tabPane.getSelectionModel().select(settingsTab);
        }
    }
}
