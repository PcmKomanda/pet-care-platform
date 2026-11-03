package app.controller.admin;

import app.enums.ReservationStatus;
import app.model.Reservation;
import app.repository.ReservationRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReservationsController {

    private static final String ALL = "All";

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, Integer> idColumn;
    @FXML private TableColumn<Reservation, String> customerColumn;
    @FXML private TableColumn<Reservation, String> petColumn;
    @FXML private TableColumn<Reservation, String> serviceColumn;
    @FXML private TableColumn<Reservation, LocalDateTime> startsAtColumn;
    @FXML private TableColumn<Reservation, String> caretakerColumn;
    @FXML private TableColumn<Reservation, BigDecimal> priceColumn;
    @FXML private TableColumn<Reservation, String> statusColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final FilteredList<Reservation> visibleReservations =
            new FilteredList<>(reservations, reservation -> true);

    @FXML public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        // PropertyValueFactory does not support nested paths like "customer.fullName".
        customerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCustomer() == null ? "" : cell.getValue().getCustomer().getFullName()));
        petColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPet() == null ? "" : cell.getValue().getPet().getName()));
        serviceColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getServiceTimeSlot().getService().getName()));
        startsAtColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(
                cell.getValue().getServiceTimeSlot().getStartDateTime()));
        caretakerColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCaretaker() == null ? "" : cell.getValue().getCaretaker().getFullName()));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("bookedPrice"));
        statusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus().toString()));

        reservationsTable.setItems(visibleReservations);
        setupFilters();

        reservations.setAll(reservationRepository.findAllWithDetails());
    }

    private void setupFilters() {
        statusFilter.getItems().add(ALL);
        for (ReservationStatus status : ReservationStatus.values()) {
            statusFilter.getItems().add(status.toString());
        }
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateFilter());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateFilter());
    }

    private void updateFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = statusFilter.getValue();
        ReservationStatus statusValue = ALL.equals(status) ? null : ReservationStatus.valueOf(status);
        visibleReservations.setPredicate(reservation ->
                (query.isEmpty() || searchText(reservation).contains(query))
                        && (statusValue == null || reservation.getStatus() == statusValue));
    }

    private static String searchText(Reservation reservation) {
        return String.join(" ",
                reservation.getCustomer().getFullName(),
                reservation.getPet().getName(),
                reservation.getServiceTimeSlot().getService().getName(),
                reservation.getServiceTimeSlot().getStartDateTime().toString(),
                reservation.getCaretaker() == null ? "" : reservation.getCaretaker().getFullName(),
                reservation.getBookedPrice().toString(),
                reservation.getStatus().toString()).toLowerCase();
    }
}
