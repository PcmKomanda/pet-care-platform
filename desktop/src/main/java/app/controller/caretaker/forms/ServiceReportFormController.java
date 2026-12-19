package app.controller.caretaker.forms;

import app.controller.common.FormController;
import app.model.Reservation;
import app.model.ServiceReport;
import app.repository.ServiceReportRepository;
import app.util.Converters;
import app.util.FormParsing;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ServiceReportFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private TextField actualStartField;
    @FXML private TextField actualEndField;
    @FXML private TextArea activityField;
    @FXML private TextField distanceField;
    @FXML private CheckBox petFedField;
    @FXML private TextArea incidentField;
    @FXML private TextArea behaviorField;

    private final ServiceReportRepository reportRepository = new ServiceReportRepository();

    private Reservation reservation;
    private ServiceReport existingReport;

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public void setExistingReport(ServiceReport report) {
        this.existingReport = report;
        if (report != null) {
            formTitleLabel.setText("Edit service report");
            actualStartField.setText(Converters.DATE_TIME_FORMAT.format(report.getActualStartTime()));
            actualEndField.setText(Converters.DATE_TIME_FORMAT.format(report.getActualEndTime()));
            actualStartField.setDisable(true);
            actualEndField.setDisable(true);
            if (report.getActivityDescription() != null) {
                activityField.setText(report.getActivityDescription());
            }
            if (report.getDistanceWalked() != null) {
                distanceField.setText(report.getDistanceWalked().toPlainString());
            }
            petFedField.setSelected(Boolean.TRUE.equals(report.getPetFed()));
            if (report.getIncidentReport() != null) {
                incidentField.setText(report.getIncidentReport());
            }
            if (report.getPetBehaviorNotes() != null) {
                behaviorField.setText(report.getPetBehaviorNotes());
            }
        } else {
            actualStartField.setText(Converters.DATE_TIME_FORMAT.format(
                    reservation.getServiceTimeSlot().getStartDateTime()));
            actualEndField.setText(Converters.DATE_TIME_FORMAT.format(
                    reservation.getServiceTimeSlot().getEndDateTime()));
        }
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            if (existingReport == null) {
                createReport();
            } else {
                updateReport();
            }
        }, "Service report was not saved");
    }

    private void createReport() {
        LocalDateTime actualStart = FormParsing.parseDateTime(actualStartField.getText(),
                "Actual start must be \"yyyy-MM-dd HH:mm\".");
        LocalDateTime actualEnd = FormParsing.parseDateTime(actualEndField.getText(),
                "Actual end must be \"yyyy-MM-dd HH:mm\".");
        String activity = activityField.getText() == null ? null : activityField.getText().trim();
        BigDecimal distance = FormParsing.parseOptionalBigDecimal(distanceField.getText(),
                "Distance walked must be a number.");

        ServiceReport report = new ServiceReport(actualStart, actualEnd,
                activity, distance, petFedField.isSelected(),
                FormParsing.textOrNull(incidentField), FormParsing.textOrNull(behaviorField),
                reservation);
        reportRepository.save(report);
    }

    private void updateReport() {
        if (activityField.getText() != null && !activityField.getText().isBlank()) {
            existingReport.addActivityDescription(activityField.getText().trim());
        }
        if (distanceField.getText() != null && !distanceField.getText().isBlank()) {
            existingReport.addDistanceWalked(FormParsing.parseOptionalBigDecimal(
                    distanceField.getText(), "Distance walked must be a number."));
        }
        if (petFedField.isSelected()) {
            existingReport.markPetFed();
        }
        if (incidentField.getText() != null && !incidentField.getText().isBlank()) {
            existingReport.addIncident(incidentField.getText().trim());
        }
        if (behaviorField.getText() != null && !behaviorField.getText().isBlank()) {
            existingReport.addPetBehaviorNotes(behaviorField.getText().trim());
        }
        reportRepository.update(existingReport);
    }
}
