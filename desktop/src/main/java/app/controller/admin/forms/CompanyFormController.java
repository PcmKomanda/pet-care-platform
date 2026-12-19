package app.controller.admin.forms;

import app.controller.common.FormController;
import app.enums.UserRole;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import app.util.Converters;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class CompanyFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField cityField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField descriptionField;
    @FXML private ComboBox<User> managerField;

    private final CompanyRepository companyRepository = new CompanyRepository();
    private final UserRepository userRepository = new UserRepository();

    private Company editTarget;

    public void setEditTarget(Company company) {
        this.editTarget = company;
        formTitleLabel.setText("Edit company");
        nameField.setText(company.getName());
        cityField.setText(company.getCity());
        addressField.setText(company.getAddress());
        phoneField.setText(company.getPhoneNumber());
        emailField.setText(company.getEmail());
        descriptionField.setText(company.getDescription());
        if (company.getManager() != null) {
            User manager = company.getManager();
            managerField.getItems().stream()
                    .filter(user -> user != null && user.getId() == manager.getId())
                    .findFirst()
                    .ifPresentOrElse(
                            managerField.getSelectionModel()::select,
                            () -> {
                                managerField.getItems().add(manager);
                                managerField.getSelectionModel().select(manager);
                            });
        }
    }

    @FXML public void initialize() {
        managerField.getItems().add(null);
        managerField.getItems().addAll(userRepository.findAll().stream()
                .filter(user -> user.getRole() == UserRole.COMPANY_MANAGER)
                .toList());
        managerField.getSelectionModel().selectFirst();
        StringConverter<User> converter = Converters.display(
                user -> user == null ? "(none)" : user.getFullName());
        managerField.setConverter(converter);
        managerField.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty ? null : converter.toString(user));
            }
        });
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            if (editTarget == null) {
                companyRepository.save(newCompany());
            } else {
                updateCompany(editTarget);
                companyRepository.update(editTarget);
            }
        }, "Company was not saved");
    }

    private Company newCompany() {
        return new Company(
                nameField.getText(),
                descriptionField.getText(),
                addressField.getText(),
                cityField.getText(),
                phoneField.getText(),
                emailField.getText(),
                managerField.getSelectionModel().getSelectedItem()
        );
    }

    private void updateCompany(Company company) {
        company.updateDetails(
                nameField.getText(),
                descriptionField.getText(),
                addressField.getText(),
                cityField.getText(),
                phoneField.getText(),
                emailField.getText()
        );

        User current = company.getManager();
        User selected = managerField.getSelectionModel().getSelectedItem();
        boolean managerChanged = current == null
                ? selected != null
                : selected == null || current.getId() != selected.getId();
        if (managerChanged) {
            if (selected != null) {
                selected.setManagedCompany(company);
            } else {
                current.setManagedCompany(null);
            }
        }
    }
}
