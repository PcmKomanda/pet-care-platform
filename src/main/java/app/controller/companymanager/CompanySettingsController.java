package app.controller.companymanager;

import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Section of the company manager shell where the manager can edit
 * the details of the company he manages. Loaded only for COMPANY_MANAGER users.
 */
public class CompanySettingsController {

    @FXML
    private Label companyMessageLabel;
    @FXML
    private TextField nameField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private TextField addressField;
    @FXML
    private TextField cityField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private Button saveButton;
    @FXML
    private Label saveMessageLabel;

    private final CompanyRepository companyRepository = new CompanyRepository();

    private Company company;
    private Runnable onSaved;

    /** Called after the company was saved, so the opening shell can refresh itself. */
    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    public void initialize() {
        User user = Session.getCurrentUser();
        company = user == null ? null : companyRepository.findByManager(user);
        if (company == null) {
            companyMessageLabel.setText("You do not manage a company.");
            saveButton.setDisable(true);
            return;
        }
        nameField.setText(company.getName());
        descriptionField.setText(company.getDescription());
        addressField.setText(company.getAddress());
        cityField.setText(company.getCity());
        phoneField.setText(company.getPhoneNumber());
        emailField.setText(company.getEmail());
    }

    @FXML
    protected void onSaveClick() {
        if (company == null) {
            return;
        }
        try {
            company.updateDetails(
                    nameField.getText(),
                    descriptionField.getText(),
                    addressField.getText(),
                    cityField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );
            companyRepository.update(company);
            showSaveMessage("Company saved.", false);
            if (onSaved != null) {
                onSaved.run();
            }
        } catch (IllegalArgumentException e) {
            showSaveMessage(e.getMessage(), true);
        }
    }

    private void showSaveMessage(String text, boolean error) {
        saveMessageLabel.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        saveMessageLabel.setText(text);
    }
}
