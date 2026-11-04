package app.controller.companymanager.forms;

import app.model.VacationPeriod;
import app.repository.VacationPeriodRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.time.LocalDate;

public class VacationPeriodFormController {

    @FXML private Label formTitleLabel;
    @FXML private DatePicker startDateField;
    @FXML private DatePicker endDateField;

    private final VacationPeriodRepository vacationRepository = new VacationPeriodRepository();

    private int companyId;
    private Integer editTargetId;
    private Runnable onSaved;

    public void setCompany(int companyId) {
        this.companyId = companyId;
    }

    public void setEditTarget(VacationPeriod vacationPeriod) {
        this.editTargetId = vacationPeriod.getId();
        formTitleLabel.setText("Edit vacation period");
        startDateField.setValue(vacationPeriod.getStartDate());
        endDateField.setValue(vacationPeriod.getEndDate());
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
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

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Vacation period was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
