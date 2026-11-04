package app.controller.companymanager.forms;

import app.enums.DayOfWeek;
import app.model.Break;
import app.model.WorkHours;
import app.repository.WorkHoursRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class WorkHoursFormController {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<DayOfWeek> dayField;
    @FXML private TextField startTimeField;
    @FXML private TextField endTimeField;
    @FXML private TextArea breaksField;

    private final WorkHoursRepository workHoursRepository = new WorkHoursRepository();

    private int companyId;
    private Integer editTargetId;
    private Runnable onSaved;

    @FXML public void initialize() {
        dayField.getItems().addAll(DayOfWeek.values());
        dayField.getSelectionModel().selectFirst();
    }

    public void setCompany(int companyId) {
        this.companyId = companyId;
    }

    public void setEditTarget(WorkHours workHours) {
        this.editTargetId = workHours.getId();
        formTitleLabel.setText("Edit work hours");
        dayField.getSelectionModel().select(workHours.getDayOfWeek());
        startTimeField.setText(TIME_FORMAT.format(workHours.getStartTime()));
        endTimeField.setText(TIME_FORMAT.format(workHours.getEndTime()));
        StringBuilder breaks = new StringBuilder();
        for (Break workBreak : workHours.getBreaks()) {
            if (breaks.length() > 0) {
                breaks.append(System.lineSeparator());
            }
            breaks.append(TIME_FORMAT.format(workBreak.getStartTime()))
                    .append(" - ")
                    .append(TIME_FORMAT.format(workBreak.getEndTime()));
        }
        breaksField.setText(breaks.toString());
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        try {
            DayOfWeek day = dayField.getSelectionModel().getSelectedItem();
            LocalTime start = parseTime(startTimeField.getText(), "Start time must be HH:mm.");
            LocalTime end = parseTime(endTimeField.getText(), "End time must be HH:mm.");
            List<LocalTime[]> desiredBreaks = parseBreaks(breaksField.getText());

            if (editTargetId == null) {
                workHoursRepository.createWithBreaks(companyId, day, start, end, desiredBreaks);
            } else {
                workHoursRepository.updateWithBreaks(editTargetId, day, start, end, desiredBreaks);
            }

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Work hours were not saved");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private static LocalTime parseTime(String text, String errorMessage) {
        try {
            return LocalTime.parse(text.trim(), TIME_FORMAT);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private static List<LocalTime[]> parseBreaks(String text) {
        List<LocalTime[]> breaks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return breaks;
        }
        for (String line : text.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("-");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Each break must be \"HH:mm - HH:mm\".");
            }
            LocalTime start = parseTime(parts[0], "Each break must be \"HH:mm - HH:mm\".");
            LocalTime end = parseTime(parts[1], "Each break must be \"HH:mm - HH:mm\".");
            breaks.add(new LocalTime[]{start, end});
        }
        return breaks;
    }

    @FXML protected void onCancelClick(ActionEvent event) {
        close(event);
    }

    private void close(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
