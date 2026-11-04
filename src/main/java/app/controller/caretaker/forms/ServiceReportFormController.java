package app.controller.caretaker.forms;

import app.model.Reservation;
import app.model.ServiceReport;
import app.repository.ServiceReportRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServiceReportFormController {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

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
    private Runnable onSaved;

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public void setExistingReport(ServiceReport report) {
        this.existingReport = report;
        if (report != null) {
            formTitleLabel.setText("Edit service report");
            actualStartField.setText(DATE_TIME_FORMAT.format(report.getActualStartTime()));
            actualEndField.setText(DATE_TIME_FORMAT.format(report.getActualEndTime()));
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
            actualStartField.setText(DATE_TIME_FORMAT.format(
                    reservation.getServiceTimeSlot().getStartDateTime()));
            actualEndField.setText(DATE_TIME_FORMAT.format(
                    reservation.getServiceTimeSlot().getEndDateTime()));
        }
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
            if (existingReport == null) {
                createReport();
            } else {
                updateReport();
            }

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Service report was not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private void createReport() {
        LocalDateTime actualStart = parseDateTime(actualStartField.getText(),
                "Actual start must be \"yyyy-MM-dd HH:mm\".");
        LocalDateTime actualEnd = parseDateTime(actualEndField.getText(),
                "Actual end must be \"yyyy-MM-dd HH:mm\".");
        String activity = activityField.getText() == null ? null : activityField.getText().trim();
        BigDecimal distance = parseOptionalBigDecimal(distanceField.getText(),
                "Distance walked must be a number.");

        ServiceReport report = new ServiceReport(actualStart, actualEnd,
                activity, distance, petFedField.isSelected(),
                textOrNull(incidentField), textOrNull(behaviorField), reservation);
        reportRepository.save(report);
    }

    private void updateReport() {
        if (activityField.getText() != null && !activityField.getText().isBlank()) {
            existingReport.addActivityDescription(activityField.getText().trim());
        }
        if (distanceField.getText() != null && !distanceField.getText().isBlank()) {
            existingReport.addDistanceWalked(parseOptionalBigDecimal(distanceField.getText(),
                    "Distance walked must be a number."));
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

    private static LocalDateTime parseDateTime(String text, String errorMessage) {
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME_FORMAT);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private static BigDecimal parseOptionalBigDecimal(String text, String errorMessage) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private static String textOrNull(TextArea area) {
        String text = area.getText();
        return text == null || text.isBlank() ? null : text.trim();
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
