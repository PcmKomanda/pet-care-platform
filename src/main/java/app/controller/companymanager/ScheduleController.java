package app.controller.companymanager;

import app.controller.companymanager.forms.VacationPeriodFormController;
import app.controller.companymanager.forms.WorkHoursFormController;
import app.model.Break;
import app.model.Company;
import app.model.User;
import app.model.VacationPeriod;
import app.model.WorkHours;
import app.repository.CompanyRepository;
import app.repository.VacationPeriodRepository;
import app.repository.WorkHoursRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ScheduleController {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML private TableView<WorkHours> workHoursTable;
    @FXML private TableColumn<WorkHours, String> dayColumn;
    @FXML private TableColumn<WorkHours, String> startColumn;
    @FXML private TableColumn<WorkHours, String> endColumn;
    @FXML private TableColumn<WorkHours, String> breaksColumn;
    @FXML private Button editWorkHoursButton;
    @FXML private Button deleteWorkHoursButton;

    @FXML private TableView<VacationPeriod> vacationTable;
    @FXML private TableColumn<VacationPeriod, String> vacationStartColumn;
    @FXML private TableColumn<VacationPeriod, String> vacationEndColumn;
    @FXML private Button editVacationButton;
    @FXML private Button deleteVacationButton;

    private final WorkHoursRepository workHoursRepository = new WorkHoursRepository();
    private final VacationPeriodRepository vacationRepository = new VacationPeriodRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();

    private Company company;

    @FXML public void initialize() {
        dayColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDayOfWeek().name()));
        startColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(TIME_FORMAT.format(cell.getValue().getStartTime())));
        endColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(TIME_FORMAT.format(cell.getValue().getEndTime())));
        breaksColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(breaksText(cell.getValue())));

        vacationStartColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_FORMAT.format(cell.getValue().getStartDate())));
        vacationEndColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_FORMAT.format(cell.getValue().getEndDate())));

        workHoursTable.getSelectionModel().selectedItemProperty().addListener((obs, old, entry) -> {
            editWorkHoursButton.setDisable(entry == null);
            deleteWorkHoursButton.setDisable(entry == null);
        });
        vacationTable.getSelectionModel().selectedItemProperty().addListener((obs, old, entry) -> {
            editVacationButton.setDisable(entry == null);
            deleteVacationButton.setDisable(entry == null);
        });

        User user = Session.getCurrentUser();
        company = user == null ? null : companyRepository.findByManager(user);
        reload();
    }

    private void reload() {
        if (company != null) {
            workHoursTable.setItems(FXCollections.observableArrayList(
                    workHoursRepository.findByCompanyWithBreaks(company)));
            vacationTable.setItems(FXCollections.observableArrayList(
                    vacationRepository.findByCompany(company)));
        }
    }

    @FXML protected void onAddWorkHoursClick() throws IOException {
        openWorkHoursForm(null);
    }

    @FXML protected void onEditWorkHoursClick() throws IOException {
        WorkHours selected = workHoursTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openWorkHoursForm(selected);
    }

    private void openWorkHoursForm(WorkHours editTarget) throws IOException {
        if (company == null) return;
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        WorkHoursFormController form = SceneManager.switchScene(stage,
                "company-manager/forms/work-hours.fxml",
                editTarget == null ? "Add work hours" : "Edit work hours");
        form.setCompany(company.getId());
        if (editTarget != null) {
            form.setEditTarget(workHoursRepository.findByIdWithBreaks(editTarget.getId()));
        }
        form.setOnSaved(this::reload);
        stage.showAndWait();
    }

    @FXML protected void onDeleteWorkHoursClick() {
        WorkHours selected = workHoursTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete work hours");
        confirmation.setContentText("Delete " + selected.getDayOfWeek() + " work hours? "
                + "This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            workHoursRepository.delete(selected);
            reload();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Work hours were not deleted");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    @FXML protected void onAddVacationClick() throws IOException {
        openVacationForm(null);
    }

    @FXML protected void onEditVacationClick() throws IOException {
        VacationPeriod selected = vacationTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        openVacationForm(selected);
    }

    private void openVacationForm(VacationPeriod editTarget) throws IOException {
        if (company == null) return;
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        VacationPeriodFormController form = SceneManager.switchScene(stage,
                "company-manager/forms/vacation-period.fxml",
                editTarget == null ? "Add vacation period" : "Edit vacation period");
        form.setCompany(company.getId());
        if (editTarget != null) {
            form.setEditTarget(vacationRepository.findById(editTarget.getId()));
        }
        form.setOnSaved(this::reload);
        stage.showAndWait();
    }

    @FXML protected void onDeleteVacationClick() {
        VacationPeriod selected = vacationTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete vacation period");
        confirmation.setContentText("Delete " + DATE_FORMAT.format(selected.getStartDate())
                + " - " + DATE_FORMAT.format(selected.getEndDate()) + "? This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            vacationRepository.delete(selected);
            reload();
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setHeaderText("Vacation period was not deleted");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }

    private static String breaksText(WorkHours workHours) {
        List<Break> breaks = workHours.getBreaks();
        if (breaks.isEmpty()) {
            return "-";
        }
        return breaks.stream()
                .map(workBreak -> TIME_FORMAT.format(workBreak.getStartTime())
                        + " - " + TIME_FORMAT.format(workBreak.getEndTime()))
                .collect(Collectors.joining(", "));
    }
}
