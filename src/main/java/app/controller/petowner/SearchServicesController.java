package app.controller.petowner;

import app.controller.petowner.forms.BookingFormController;
import app.enums.PetSpecies;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import app.model.Service;
import app.model.User;
import app.repository.PetRepository;
import app.repository.ServiceRepository;
import app.repository.ServiceTimeSlotRepository;
import app.util.SceneManager;
import app.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchServicesController {

    private static final String ALL = "All";
    private static final String CARD_STYLE =
            "-fx-background-color: white; -fx-background-radius: 6; "
                    + "-fx-border-color: #dddddd; -fx-border-radius: 6; -fx-padding: 12;";
    private static final String DETAIL_STYLE = "-fx-font-size: 12px; -fx-text-fill: #555555;";
    private static final String VALUE_STYLE = "-fx-font-size: 12px; -fx-font-weight: bold;";

    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> speciesFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TextField searchField;
    @FXML private VBox cardsBox;

    private final ServiceRepository serviceRepository = new ServiceRepository();
    private final ServiceTimeSlotRepository timeSlotRepository = new ServiceTimeSlotRepository();
    private final PetRepository petRepository = new PetRepository();

    private List<Service> services;
    private Map<Integer, BigDecimal[]> priceRanges = new HashMap<>();

    @FXML public void initialize() {
        setupFilters();

        services = serviceRepository.findAllWithCompanyAndSpecies().stream().distinct().toList();
        for (Object[] row : timeSlotRepository.findPriceRanges()) {
            priceRanges.put((Integer) row[0], new BigDecimal[]{(BigDecimal) row[1], (BigDecimal) row[2]});
        }
        updateCards();
    }

    private void setupFilters() {
        typeFilter.getItems().add(ALL);
        for (ServiceType type : ServiceType.values()) {
            typeFilter.getItems().add(type.name());
        }
        typeFilter.getSelectionModel().selectFirst();

        speciesFilter.getItems().add(ALL);
        for (PetSpecies species : PetSpecies.values()) {
            speciesFilter.getItems().add(species.name());
        }
        speciesFilter.getSelectionModel().selectFirst();

        statusFilter.getItems().add(ALL);
        for (ServiceStatus status : ServiceStatus.values()) {
            statusFilter.getItems().add(status.name());
        }
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, query) -> updateCards());
        typeFilter.valueProperty().addListener((obs, old, value) -> updateCards());
        speciesFilter.valueProperty().addListener((obs, old, value) -> updateCards());
        statusFilter.valueProperty().addListener((obs, old, value) -> updateCards());
    }

    private void updateCards() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String type = ALL.equals(typeFilter.getValue()) ? null : typeFilter.getValue();
        String species = ALL.equals(speciesFilter.getValue()) ? null : speciesFilter.getValue();
        String status = ALL.equals(statusFilter.getValue()) ? null : statusFilter.getValue();

        cardsBox.getChildren().clear();
        boolean any = false;
        for (Service service : services) {
            if (priceRanges.get(service.getId()) == null
                    || !matches(service, query, type, species, status)) {
                continue;
            }
            any = true;
            cardsBox.getChildren().add(createCard(service));
        }
        if (!any) {
            Label empty = new Label("No services match your search.");
            empty.setStyle("-fx-font-size: 14px; -fx-text-fill: #888888;");
            cardsBox.getChildren().add(empty);
        }
    }

    private static boolean matches(Service service, String query, String type, String species, String status) {
        boolean matchesQuery = query.isEmpty() || searchText(service).contains(query);
        boolean matchesType = type == null || service.getType().name().equals(type);
        boolean matchesSpecies = species == null
                || service.getSpecies().stream().anyMatch(s -> s.name().equals(species));
        boolean matchesStatus = status == null || service.getStatus().name().equals(status);
        return matchesQuery && matchesType && matchesSpecies && matchesStatus;
    }

    private static String searchText(Service service) {
        return String.join(" ",
                service.getName(),
                service.getDescription() == null ? "" : service.getDescription(),
                service.getCompany().getName(),
                service.getType().name(),
                service.getStatus().name()).toLowerCase();
    }

    private VBox createCard(Service service) {
        Label nameLabel = new Label(service.getName());
        nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label companyLabel = new Label("by " + service.getCompany().getName());
        companyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #777777;");

        VBox left = new VBox(4.0, nameLabel, companyLabel);
        if (service.getDescription() != null && !service.getDescription().isBlank()) {
            Label descriptionLabel = new Label(service.getDescription());
            descriptionLabel.setWrapText(true);
            descriptionLabel.setStyle("-fx-font-size: 13px;");
            descriptionLabel.setMaxWidth(420);
            left.getChildren().add(descriptionLabel);
        }
        left.setAlignment(Pos.TOP_LEFT);

        VBox right = new VBox(4.0,
                detailRow("Type", service.getType().name()),
                detailRow("Duration", service.getDurationMinutes() + " min"),
                detailRow("Species", speciesText(service)),
                detailRow("Weight", weightText(service)),
                detailRow("Price", priceText(service)),
                detailRow("Status", service.getStatus().name()));
        right.setAlignment(Pos.TOP_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);
        Button bookButton = new Button("Book");
        bookButton.setOnAction(event -> openBooking(service));

        VBox card = new VBox(8.0,
                new HBox(16.0, left, spacer, right),
                new HBox(buttonSpacer, bookButton));
        card.setStyle(CARD_STYLE);
        return card;
    }

    private void openBooking(Service service) {
        User user = Session.getCurrentUser();
        if (user == null) {
            return;
        }
        try {
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            BookingFormController form = SceneManager.switchScene(stage,
                    "pet-owner/forms/booking.fxml", "Book service");
            form.setService(service);
            form.setPets(petRepository.findByOwnerWithReservations(user));
            stage.showAndWait();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Booking dialog failed to open");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private static HBox detailRow(String label, String value) {
        Label nameLabel = new Label(label + ": ");
        nameLabel.setStyle(DETAIL_STYLE);
        Label valueLabel = new Label(value);
        valueLabel.setStyle(VALUE_STYLE);
        return new HBox(2.0, nameLabel, valueLabel);
    }

    private static String speciesText(Service service) {
        if (service.getSpecies().isEmpty()) {
            return "Any";
        }
        return service.getSpecies().stream()
                .map(PetSpecies::name)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }

    private static String weightText(Service service) {
        BigDecimal min = service.getMinPetWeight();
        BigDecimal max = service.getMaxPetWeight();
        if (min == null && max == null) {
            return "Any";
        }
        if (max == null) {
            return "\u2265 " + min.toPlainString();
        }
        if (min == null) {
            return "\u2264 " + max.toPlainString();
        }
        return min.toPlainString() + " - " + max.toPlainString();
    }

    private String priceText(Service service) {
        BigDecimal[] range = priceRanges.get(service.getId());
        if (range[0].compareTo(range[1]) == 0) {
            return range[0].toPlainString();
        }
        return range[0].toPlainString() + " - " + range[1].toPlainString();
    }
}
