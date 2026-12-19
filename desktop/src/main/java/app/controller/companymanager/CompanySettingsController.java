package app.controller.companymanager;

import app.controller.common.ProfileCommentsController;
import app.model.Company;
import app.repository.CompanyRepository;
import app.util.SceneManager;
import app.util.InlineMessage;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;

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

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    public void initialize() {
        company = companyRepository.findByManager(Session.requireUser());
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
    protected void onCommentsClick() throws IOException {
        if (company == null) {
            return;
        }
        SceneManager.showModal("common/profile-comments.fxml", "Company comments",
                (ProfileCommentsController view) -> view.setCompany(company));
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
            InlineMessage.show(saveMessageLabel, "Company saved.", false);
            if (onSaved != null) {
                onSaved.run();
            }
        } catch (IllegalArgumentException e) {
            InlineMessage.show(saveMessageLabel, e.getMessage(), true);
        }
    }
}
