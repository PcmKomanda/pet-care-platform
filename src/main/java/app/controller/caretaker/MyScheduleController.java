package app.controller.caretaker;

import app.controller.common.AbstractScheduleController;
import app.model.Company;
import app.model.User;
import app.repository.UserRepository;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MyScheduleController extends AbstractScheduleController {

    @FXML private Label companyLabel;

    private final UserRepository userRepository = new UserRepository();

    @FXML public void initialize() {
        setupScheduleColumns();

        User user = userRepository.findByIdWithEmployerCompany(Session.requireUser().getId());
        Company company = user == null ? null : user.getEmployerCompany();
        if (company == null) {
            return;
        }

        companyLabel.setText("Company: " + company.getName());
        loadSchedule(company);
    }
}
