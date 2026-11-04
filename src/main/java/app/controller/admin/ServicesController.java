package app.controller.admin;

import app.controller.common.AbstractServicesController;
import app.model.Service;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;

public class ServicesController extends AbstractServicesController {

    @FXML private TableColumn<Service, String> companyColumn;

    @FXML public void initialize() {
        setupCommonColumns();
        companyColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCompany() == null ? "" : cell.getValue().getCompany().getName()));

        installFilters();
        listenSelection();
        reloadServices();
    }

    @Override
    protected void reloadServices() {
        services.setAll(serviceRepository.findAllWithCompanyAndSpecies());
    }
}
