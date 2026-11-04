package app.controller.companymanager.forms;

import app.controller.common.FormController;
import app.model.VacationPeriod;
import app.repository.VacationPeriodRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.time.LocalDate;

public class VacationPeriodFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private DatePicker startDateField;
    @FXML private DatePicker endDateField;

    private final VacationPeriodRepository vacationRepository = new VacationPeriodRepository();

    private int companyId;
    private Integer editTargetId;

    public void setCompany(int companyId) {
        this.companyId = companyId;
    }

    public void setEditTarget(VacationPeriod vacationPeriod) {
        this.editTargetId = vacationPeriod.getId();
        formTitleLabel.setText("Edit vacation period");
        startDateField.setValue(vacationPeriod.getStartDate());
        endDateField.setValue(vacationPeriod.getEndDate());
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            LocalDate start = startDateField.getValue();
            LocalDate end = endDateField.getValue();
            if (start == null || end == null) {
                throw new IllegalArgumentException("Select both dates.");
            }

            if (editTargetId == null) {
                vacationRepository.createForCompany(companyId, start, end);
            } else {
                VacationPeriod vacationPeriod = vacationRepository.findById(editTargetId);
                vacationPeriod.updateDetails(start, end);
                vacationRepository.update(vacationPeriod);
            }
        }, "Vacation period was not saved");
    }
}
