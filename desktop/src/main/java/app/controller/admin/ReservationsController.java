package app.controller.admin;

import app.controller.common.AbstractReservationsController;
import app.model.Reservation;
import app.util.Alerts;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;

import java.time.LocalDateTime;

public class ReservationsController extends AbstractReservationsController {

    @FXML private TableColumn<Reservation, String> caretakerColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> startsAtColumn;
    @FXML private Button deleteButton;

    @FXML public void initialize() {
        setupCommonColumns();
        setupCaretakerColumn(caretakerColumn);
        startsAtColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(
                cell.getValue().getServiceTimeSlot().getStartDateTime()));

        installFilters();
        listenSelection();
        reloadReservations();
    }

    @Override
    protected void updateActionButtons(Reservation reservation) {
        super.updateActionButtons(reservation);
        deleteButton.setDisable(reservation == null);
    }

    @FXML protected void onDeleteClick() {
        Reservation selected = selectedReservation();
        if (selected == null) return;

        if (!Alerts.confirm("Delete reservation", "Delete reservation #" + selected.getId()
                + " of " + selected.getCustomer().getFullName() + "? This cannot be undone.")) {
            return;
        }

        try {
            reservationRepository.delete(selected);
            reloadReservations();
        } catch (RuntimeException e) {
            Alerts.error("Reservation was not deleted", "The reservation still has linked records "
                    + "(reviews, messages or a service report) that must be removed first.");
        }
    }

    @Override
    protected void reloadReservations() {
        reservations.setAll(reservationRepository.findAllWithDetails());
    }

    @Override
    protected String searchText(Reservation reservation) {
        return String.join(" ",
                reservation.getCustomer().getFullName(),
                reservation.getPet().getName(),
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getStartDateTime().toString(),
                reservation.getCaretaker() == null ? "" : reservation.getCaretaker().getFullName(),
                reservation.getBookedPrice().toString(),
                reservation.getStatus().toString());
    }
}
