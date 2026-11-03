package app.controller.admin.forms;

import app.enums.UserRole;
import app.model.Company;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.UserRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class CompanyFormController {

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

    private Runnable onSaved;
    private Company editTarget;

    /** Called after a company was saved, so the opening view can refresh itself. */
    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    /** Switches the dialog into edit mode and pre-fills the form with the company's data. */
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
                                // The current manager is not a COMPANY_MANAGER (role changed
                                // after assignment) - still show him so the combo is not empty.
                                managerField.getItems().add(manager);
                                managerField.getSelectionModel().select(manager);
                            });
        }
    }

    @FXML public void initialize() {
        // First item is null = "(none)" - lets the admin remove the manager from a company.
        managerField.getItems().add(null);
        managerField.getItems().addAll(userRepository.findAll().stream()
                .filter(user -> user.getRole() == UserRole.COMPANY_MANAGER)
                .toList());
        managerField.getSelectionModel().selectFirst();
        StringConverter<User> converter = new StringConverter<>() {
            @Override
            public String toString(User user) {
                return user == null ? "(none)" : user.getFullName();
            }

            @Override
            public User fromString(String text) {
                return null;
            }
        };
        managerField.setConverter(converter);
        // Without a cell factory the popup would render raw "app.model.User@...".
        managerField.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty ? null : converter.toString(user));
            }
        });
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
            if (editTarget == null) {
                companyRepository.save(newCompany());
            } else {
                updateCompany(editTarget);
                companyRepository.update(editTarget);
            }

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Company was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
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

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
