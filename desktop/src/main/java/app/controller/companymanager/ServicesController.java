package app.controller.companymanager;

import app.controller.common.AbstractServicesController;
import app.controller.companymanager.forms.ServiceFormController;
import app.model.Company;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;

import java.io.IOException;

public class ServicesController extends AbstractServicesController {

    private final CompanyRepository companyRepository = new CompanyRepository();

    private Company company;

    @FXML
    public void initialize() {
        setupCommonColumns();
        installFilters();
        listenSelection();

        company = companyRepository.findByManager(Session.requireUser());
        reloadServices();
    }

    @Override
    protected void reloadServices() {
        if (company != null) {
            services.setAll(serviceRepository.findByCompanyWithSpecies(company));
        }
    }

    @FXML protected void onAddClick() throws IOException {
        SceneManager.showModal("company-manager/forms/service.fxml", "Add service",
                (ServiceFormController form) -> {
                    form.setCompany(company);
                    form.setOnSaved(this::reloadServices);
                });
    }
}
