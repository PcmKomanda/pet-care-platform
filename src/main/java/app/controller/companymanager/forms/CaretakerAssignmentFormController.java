package app.controller.companymanager.forms;

import app.model.Reservation;
import app.model.User;
import app.repository.ReservationRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.util.List;

public class CaretakerAssignmentFormController {

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<User> caretakerField;

    private final ReservationRepository reservationRepository = new ReservationRepository();

    private Reservation reservation;
    private Runnable onSaved;

    public void setEmployees(List<User> employees) {
        caretakerField.setConverter(new StringConverter<>() {
            @Override
            public String toString(User user) {
                return user == null ? "(none)" : user.getFullName();
            }

            @Override
            public User fromString(String text) {
                return null;
            }
        });
        caretakerField.getItems().add(null);
        caretakerField.getItems().addAll(employees);
        caretakerField.getSelectionModel().selectFirst();
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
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
        try {
            reservation.assignCaretaker(caretakerField.getSelectionModel().getSelectedItem());
            reservationRepository.update(reservation);

            if (onSaved != null) {
                onSaved.run();
            }
            close(event);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Caretaker was not assigned");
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
