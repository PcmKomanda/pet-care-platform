package app.controller.petowner.forms;

import app.controller.common.FormController;
import app.enums.ReservationStatus;
import app.model.Pet;
import app.model.Reservation;
import app.model.Service;
import app.model.ServiceTimeSlot;
import app.model.User;
import app.repository.ReservationRepository;
import app.repository.ServiceTimeSlotRepository;
import app.repository.UserRepository;
import app.util.Alerts;
import app.util.Converters;
import app.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.util.List;

public class BookingFormController extends FormController {

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<Pet> petField;
    @FXML private ComboBox<ServiceTimeSlot> timeSlotField;
    @FXML private Button saveButton;

    private final ServiceTimeSlotRepository timeSlotRepository = new ServiceTimeSlotRepository();
    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final UserRepository userRepository = new UserRepository();

    private Service service;

    @FXML public void initialize() {
        petField.setConverter(Converters.display(
                pet -> pet == null ? "" : pet.getName() + " (" + pet.getSpecies().name() + ")"));
        timeSlotField.setConverter(Converters.display(timeSlot -> {
            if (timeSlot == null) {
                return "";
            }
            String text = Converters.DATE_TIME_FORMAT.format(timeSlot.getStartDateTime())
                    + " - " + timeSlot.getEndDateTime().toLocalTime()
                    + " (" + timeSlot.getPrice().toPlainString() + ")";
            if (!hasFreePlaces(timeSlot)) {
                text += " - No spaces left";
            }
            return text;
        }));

        timeSlotField.getSelectionModel().selectedItemProperty().addListener((obs, old, slot) ->
                saveButton.setDisable(slot == null || !hasFreePlaces(slot)));
    }

    public void setService(Service service) {
        this.service = service;
        formTitleLabel.setText("Book \"" + service.getName() + "\"");

        List<ServiceTimeSlot> slots = timeSlotRepository.findBookableByService(service);
        timeSlotField.getItems().addAll(slots);
        slots.stream().filter(BookingFormController::hasFreePlaces).findFirst()
                .ifPresentOrElse(
                        slot -> timeSlotField.getSelectionModel().select(slot),
                        () -> timeSlotField.getSelectionModel().selectFirst());
        saveButton.setDisable(!slots.isEmpty()
                ? !hasFreePlaces(timeSlotField.getSelectionModel().getSelectedItem())
                : true);
    }

    private static boolean hasFreePlaces(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) {
            return false;
        }
        long occupying = timeSlot.getReservations().stream()
                .filter(reservation -> reservation.getStatus() != ReservationStatus.CANCELLED
                        && reservation.getStatus() != ReservationStatus.REJECTED)
                .count();
        return occupying < timeSlot.getMaxAnimals();
    }

    public void setPets(List<Pet> pets) {
        petField.getItems().addAll(pets);
        petField.getSelectionModel().selectFirst();
    }

    @FXML protected void onBookClick(ActionEvent event) {
        save(event, () -> {
            Pet pet = petField.getSelectionModel().getSelectedItem();
            ServiceTimeSlot timeSlot = timeSlotField.getSelectionModel().getSelectedItem();
            if (pet == null) {
                throw new IllegalArgumentException("Select a pet.");
            }
            if (timeSlot == null) {
                throw new IllegalArgumentException("Select a time slot.");
            }

            User customer = userRepository.findByIdWithReservations(Session.requireUser().getId());

            Reservation reservation = new Reservation(timeSlot.getPrice(),
                    ReservationStatus.PENDING, pet, timeSlot, customer, null);
            reservationRepository.save(reservation);

            Alerts.information("Reservation created", "Your reservation for \"" + pet.getName()
                    + "\" at " + Converters.DATE_TIME_FORMAT.format(timeSlot.getStartDateTime())
                    + " was created with status PENDING.");
        }, "Reservation was not created");
    }
}
