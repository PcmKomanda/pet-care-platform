package app.controller.petowner.forms;

import app.controller.common.ProfileCommentsController;
import app.model.Company;
import app.model.User;
import app.repository.UserRepository;
import app.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class CompanyEmployeesController {

    @FXML private Label titleLabel;
    @FXML private TableView<User> employeesTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private Button commentsButton;

    private final UserRepository userRepository = new UserRepository();
    private final ObservableList<User> employees = FXCollections.observableArrayList();

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        employeesTable.setItems(employees);

        employeesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, user) ->
                commentsButton.setDisable(user == null));
    }

    public void setCompany(Company company) {
        titleLabel.setText("Employees of \"" + company.getName() + "\"");
        employees.setAll(userRepository.findByEmployerCompany(company));
    }

    @FXML protected void onCommentsClick() throws IOException {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        ProfileCommentsController view = SceneManager.switchScene(stage,
                "common/profile-comments.fxml", "Employee comments");
        view.setProfileOwner(selected);
        stage.showAndWait();
    }
}
