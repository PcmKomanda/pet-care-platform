package app.controller.companymanager.forms;

import app.controller.common.FormController;
import app.model.Service;
import app.model.ServiceTimeSlot;
import app.repository.ServiceTimeSlotRepository;
import app.util.Converters;
import app.util.FormParsing;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TimeSlotFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<Service> serviceField;
    @FXML private TextField priceField;
    @FXML private TextField maxAnimalsField;
    @FXML private DatePicker startDateField;
    @FXML private TextField startTimeField;
    @FXML private DatePicker endDateField;
    @FXML private TextField endTimeField;
    @FXML private CheckBox availableField;

    private final ServiceTimeSlotRepository timeSlotRepository = new ServiceTimeSlotRepository();

    private ServiceTimeSlot editTarget;

    public void setServices(List<Service> services) {
        serviceField.setConverter(Converters.display(
                service -> service == null ? "" : service.getName()));
        serviceField.getItems().addAll(services);
        serviceField.getSelectionModel().selectFirst();
    }

    @FXML public void initialize() {
        serviceField.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, service) -> applyDefaultEnd());
        startDateField.valueProperty().addListener((obs, old, date) -> applyDefaultEnd());
        startTimeField.textProperty().addListener((obs, old, time) -> applyDefaultEnd());
    }

    private void applyDefaultEnd() {
        if (endDateField.getValue() != null) {
            return;
        }
        Service service = serviceField.getSelectionModel().getSelectedItem();
        if (service == null || startDateField.getValue() == null) {
            return;
        }
        try {
            LocalDateTime start = FormParsing.parseDateTime(
                    startDateField.getValue(), startTimeField.getText(), "");
            LocalDateTime end = start.plusMinutes(service.getDurationMinutes());
            endDateField.setValue(end.toLocalDate());
            endTimeField.setText(end.toLocalTime().toString());
        } catch (RuntimeException ignored) {
        }
    }

    public void setEditTarget(ServiceTimeSlot timeSlot) {
        this.editTarget = timeSlot;
        formTitleLabel.setText("Edit time slot");
        Service target = timeSlot.getService();
        serviceField.getItems().stream()
                .filter(service -> service.getId() == target.getId())
                .findFirst()
                .ifPresent(service -> serviceField.getSelectionModel().select(service));
        priceField.setText(timeSlot.getPrice().toPlainString());
        maxAnimalsField.setText(String.valueOf(timeSlot.getMaxAnimals()));
        startDateField.setValue(timeSlot.getStartDateTime().toLocalDate());
        startTimeField.setText(timeSlot.getStartDateTime().toLocalTime().toString());
        endDateField.setValue(timeSlot.getEndDateTime().toLocalDate());
        endTimeField.setText(timeSlot.getEndDateTime().toLocalTime().toString());
        availableField.setSelected(timeSlot.isAvailable());
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            Service service = serviceField.getSelectionModel().getSelectedItem();
            if (service == null) {
                throw new IllegalArgumentException("Select a service.");
            }
            BigDecimal price = FormParsing.parseBigDecimal(priceField.getText(),
                    "Price must be a non-negative number.");
            int maxAnimals = FormParsing.parseInt(maxAnimalsField.getText(),
                    "Max animals must be a positive integer.");
            LocalDateTime start = FormParsing.parseDateTime(startDateField.getValue(),
                    startTimeField.getText(),
                    "Enter a valid start date and time (HH:mm).");
            LocalDateTime end = FormParsing.parseDateTime(endDateField.getValue(),
                    endTimeField.getText(),
                    "Enter a valid end date and time (HH:mm).");

            if (editTarget == null) {
                ServiceTimeSlot timeSlot = new ServiceTimeSlot(
                        price, maxAnimals, start, end, availableField.isSelected(), service);
                timeSlotRepository.save(timeSlot);
            } else {
                editTarget.updateDetails(price, maxAnimals, start, end, availableField.isSelected());
                timeSlotRepository.update(editTarget);
            }
        }, "Time slot was not saved");
    }
}
