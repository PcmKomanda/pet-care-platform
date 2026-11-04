package app.controller.companymanager.forms;

import app.controller.common.FormController;
import app.model.Reservation;
import app.model.User;
import app.repository.ReservationRepository;
import app.util.Converters;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.util.List;

public class CaretakerAssignmentFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<User> caretakerField;

    private final ReservationRepository reservationRepository = new ReservationRepository();

    private Reservation reservation;

    public void setEmployees(List<User> employees) {
        StringConverter<User> converter = Converters.display(
                user -> user == null ? "(none)" : user.getFullName());
        caretakerField.setConverter(converter);
        caretakerField.getItems().add(null);
        caretakerField.getItems().addAll(employees);
        caretakerField.getSelectionModel().selectFirst();
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        formTitleLabel.setText("Assign caretaker to reservation #" + reservation.getId());
        User current = reservation.getCaretaker();
        if (current == null) {
            caretakerField.getSelectionModel().selectFirst();
        } else {
            caretakerField.getItems().stream()
                    .filter(user -> user != null && user.getId() == current.getId())
                    .findFirst()
                    .ifPresent(user -> caretakerField.getSelectionModel().select(user));
        }
    }

    @FXML protected void onSaveClick(ActionEvent event) {
        save(event, () -> {
            reservation.assignCaretaker(caretakerField.getSelectionModel().getSelectedItem());
            reservationRepository.update(reservation);
        }, "Caretaker was not assigned");
    }
}
