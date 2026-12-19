package app.controller.companymanager;

import app.controller.common.AbstractScheduleController;
import app.controller.companymanager.forms.VacationPeriodFormController;
import app.controller.companymanager.forms.WorkHoursFormController;
import app.model.Company;
import app.model.VacationPeriod;
import app.model.WorkHours;
import app.repository.CompanyRepository;
import app.util.Alerts;
import app.util.SceneManager;
import app.util.Session;
import app.util.Tables;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;

public class ScheduleController extends AbstractScheduleController {

    @FXML private Button editWorkHoursButton;
    @FXML private Button deleteWorkHoursButton;
    @FXML private Button editVacationButton;
    @FXML private Button deleteVacationButton;

    private final CompanyRepository companyRepository = new CompanyRepository();

    private Company company;

    @FXML public void initialize() {
        setupScheduleColumns();

        Tables.bindSelection(workHoursTable, editWorkHoursButton, deleteWorkHoursButton);
        Tables.bindSelection(vacationTable, editVacationButton, deleteVacationButton);

        company = companyRepository.findByManager(Session.requireUser());
        reload();
    }

    private void reload() {
        if (company != null) {
            loadSchedule(company);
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
        SceneManager.showModal("company-manager/forms/work-hours.fxml",
                editTarget == null ? "Add work hours" : "Edit work hours",
                (WorkHoursFormController form) -> {
                    form.setCompany(company.getId());
                    if (editTarget != null) {
                        form.setEditTarget(workHoursRepository.findByIdWithBreaks(editTarget.getId()));
                    }
                    form.setOnSaved(this::reload);
                });
    }

    @FXML protected void onDeleteWorkHoursClick() {
        WorkHours selected = workHoursTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!Alerts.confirm("Delete work hours", "Delete " + selected.getDayOfWeek()
                + " work hours? This cannot be undone.")) {
            return;
        }

        Alerts.guarded("Work hours were not deleted", () -> {
            workHoursRepository.delete(selected);
            reload();
        });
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
        SceneManager.showModal("company-manager/forms/vacation-period.fxml",
                editTarget == null ? "Add vacation period" : "Edit vacation period",
                (VacationPeriodFormController form) -> {
                    form.setCompany(company.getId());
                    if (editTarget != null) {
                        form.setEditTarget(vacationRepository.findById(editTarget.getId()));
                    }
                    form.setOnSaved(this::reload);
                });
    }

    @FXML protected void onDeleteVacationClick() {
        VacationPeriod selected = vacationTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!Alerts.confirm("Delete vacation period", "Delete "
                + DATE_FORMAT.format(selected.getStartDate())
                + " - " + DATE_FORMAT.format(selected.getEndDate()) + "? This cannot be undone.")) {
            return;
        }

        Alerts.guarded("Vacation period was not deleted", () -> {
            vacationRepository.delete(selected);
            reload();
        });
    }
}
