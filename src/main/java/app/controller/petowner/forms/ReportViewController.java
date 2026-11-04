package app.controller.petowner.forms;

import app.model.ServiceReport;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;

public class ReportViewController {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label actualStartLabel;
    @FXML private Label actualEndLabel;
    @FXML private Label activityLabel;
    @FXML private Label distanceLabel;
    @FXML private Label petFedLabel;
    @FXML private Label incidentLabel;
    @FXML private Label behaviorLabel;

    public void setReport(ServiceReport report) {
        actualStartLabel.setText(DATE_TIME_FORMAT.format(report.getActualStartTime()));
        actualEndLabel.setText(DATE_TIME_FORMAT.format(report.getActualEndTime()));
        activityLabel.setText(textOrDash(report.getActivityDescription()));
        distanceLabel.setText(report.getDistanceWalked() == null
                ? "-" : report.getDistanceWalked().toPlainString());
        petFedLabel.setText(Boolean.TRUE.equals(report.getPetFed()) ? "Yes" : "No");
        incidentLabel.setText(textOrDash(report.getIncidentReport()));
        behaviorLabel.setText(textOrDash(report.getPetBehaviorNotes()));
    }

    private static String textOrDash(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }

    @FXML protected void onCloseClick(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
