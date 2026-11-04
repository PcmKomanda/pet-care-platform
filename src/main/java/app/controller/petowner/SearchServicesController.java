package app.controller.petowner;

import app.controller.petowner.forms.BookingFormController;
import app.enums.PetSpecies;
import app.enums.ServiceLocation;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import app.model.Service;
import app.model.User;
import app.repository.PetRepository;
import app.repository.ReservationRepository;
import app.repository.ReviewRepository;
import app.repository.ServiceRepository;
import app.repository.ServiceTimeSlotRepository;
import app.util.Alerts;
import app.util.CardList;
import app.util.Cards;
import app.util.SceneManager;
import app.util.Session;
import app.util.TableFilters;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class SearchServicesController {

    private static final String AVAILABILITY_NOW = "Available now";
    private static final String AVAILABILITY_UPCOMING = "Has upcoming slots";

    private static final String LOCATION_AT_COMPANY = "At company";
    private static final String LOCATION_AT_OWNER_HOME = "At owner's home";

    private static final String SORT_DEFAULT = "Default";
    private static final String SORT_PRICE_ASC = "Price (low to high)";
    private static final String SORT_PRICE_DESC = "Price (high to low)";
    private static final String SORT_RATING = "Rating (high to low)";
    private static final String SORT_POPULARITY = "Popularity (most booked)";

    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> speciesFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> cityFilter;
    @FXML private ComboBox<String> durationFilter;
    @FXML private ComboBox<String> ratingFilter;
    @FXML private ComboBox<String> availabilityFilter;
    @FXML private ComboBox<String> locationFilter;
    @FXML private ComboBox<String> sortFilter;
    @FXML private DatePicker dateFilter;
    @FXML private TextField timeFilter;
    @FXML private TextField weightFilter;
    @FXML private TextField minPriceFilter;
    @FXML private TextField maxPriceFilter;
    @FXML private TextField searchField;
    @FXML private VBox cardsBox;

    private final ServiceRepository serviceRepository = new ServiceRepository();
    private final ServiceTimeSlotRepository timeSlotRepository = new ServiceTimeSlotRepository();
    private final ReviewRepository reviewRepository = new ReviewRepository();
    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final PetRepository petRepository = new PetRepository();
    private final Map<Integer, BigDecimal[]> priceRanges = new HashMap<>();
    private final Map<Integer, Double> averageRatings = new HashMap<>();
    private final Map<Integer, Long> reservationCounts = new HashMap<>();
    private CardList<Service> cards;

    @FXML public void initialize() {
        for (Object[] row : timeSlotRepository.findPriceRanges()) {
            priceRanges.put((Integer) row[0], new BigDecimal[]{(BigDecimal) row[1], (BigDecimal) row[2]});
        }
        for (Object[] row : reviewRepository.findAverageRatingsByCompany()) {
            averageRatings.put((Integer) row[0], ((Number) row[1]).doubleValue());
        }
        for (Object[] row : reservationRepository.findReservationCountsByService()) {
            reservationCounts.put((Integer) row[0], ((Number) row[1]).longValue());
        }
        List<Service> services = serviceRepository.findAllWithCompanySpeciesAndTimeSlots().stream()
                .distinct()
                .filter(service -> priceRanges.containsKey(service.getId()))
                .toList();

        cards = CardList.install(searchField, cardsBox, SearchServicesController::searchText,
                        this::createCard, "No services match your search.")
                .addEnumFilter(typeFilter, ServiceType.class,
                        (service, type) -> service.getType() == type)
                .addEnumFilter(speciesFilter, PetSpecies.class,
                        (service, species) -> service.getSpecies().contains(species))
                .addEnumFilter(statusFilter, ServiceStatus.class,
                        (service, status) -> service.getStatus() == status)
                .addFilter(cityFilter, cityOptions(services), Function.identity(),
                        (service, city) -> service.getCompany().getCity().equalsIgnoreCase(city))
                .addValueFilter(dateFilter.valueProperty(),
                        (service, date) -> hasSlotOn(service, date))
                .addValueFilter(timeFilter.textProperty(),
                        (service, time) -> hasSlotOn(service, dateFilter.getValue()))
                .addTextFieldFilter(weightFilter, SearchServicesController::parseWeight,
                        SearchServicesController::fitsWeight)
                .addTextFieldFilter(minPriceFilter, SearchServicesController::parsePrice,
                        (service, price) -> serviceMinPrice(service).compareTo(price) >= 0)
                .addTextFieldFilter(maxPriceFilter, SearchServicesController::parsePrice,
                        (service, price) -> serviceMinPrice(service).compareTo(price) <= 0)
                .addFilter(durationFilter, durationOptions(), SearchServicesController::parseMaxDuration,
                        (service, minutes) -> service.getDurationMinutes() <= minutes)
                .addFilter(ratingFilter, ratingOptions(), SearchServicesController::parseMinRating,
                        (service, rating) -> companyRating(service) >= rating)
                .addFilter(availabilityFilter, availabilityOptions(), Function.identity(),
                        SearchServicesController::matchesAvailability)
                .addFilter(locationFilter, locationOptions(), SearchServicesController::parseLocation,
                        (service, location) -> service.getLocation() == location);

        sortFilter.getItems().addAll(sortOptions());
        sortFilter.getSelectionModel().selectFirst();
        sortFilter.valueProperty().addListener((obs, old, value) ->
                cards.setComparator(comparatorFor(value)));

        cards.setItems(services);
    }

    private static List<String> locationOptions() {
        return List.of(TableFilters.ALL, LOCATION_AT_COMPANY, LOCATION_AT_OWNER_HOME);
    }

    private static ServiceLocation parseLocation(String text) {
        return LOCATION_AT_COMPANY.equals(text)
                ? ServiceLocation.AT_COMPANY
                : ServiceLocation.AT_OWNER_HOME;
    }

    private static List<String> sortOptions() {
        return List.of(SORT_DEFAULT, SORT_PRICE_ASC, SORT_PRICE_DESC, SORT_RATING, SORT_POPULARITY);
    }

    private Comparator<Service> comparatorFor(String option) {
        if (SORT_PRICE_ASC.equals(option) || SORT_PRICE_DESC.equals(option)) {
            Comparator<Service> byPrice = Comparator
                    .comparing((Service service) -> priceRanges.get(service.getId())[0]);
            return SORT_PRICE_DESC.equals(option)
                    ? byPrice.reversed().thenComparing(Service::getName, String::compareToIgnoreCase)
                    : byPrice.thenComparing(Service::getName, String::compareToIgnoreCase);
        }
        if (SORT_RATING.equals(option)) {
            return Comparator.comparingDouble((Service service) -> companyRating(service))
                    .reversed()
                    .thenComparing(Service::getName, String::compareToIgnoreCase);
        }
        if (SORT_POPULARITY.equals(option)) {
            return Comparator.comparingLong((Service service) ->
                            reservationCounts.getOrDefault(service.getId(), 0L))
                    .reversed()
                    .thenComparing(Service::getName, String::compareToIgnoreCase);
        }
        return null;
    }

    private static List<String> cityOptions(List<Service> services) {
        List<String> options = new ArrayList<>(List.of(TableFilters.ALL));
        services.stream()
                .map(service -> service.getCompany().getCity())
                .filter(Objects::nonNull)
                .distinct()
                .sorted(String::compareToIgnoreCase)
                .forEach(options::add);
        return options;
    }

    private static List<String> durationOptions() {
        return List.of(TableFilters.ALL, "Up to 30 min", "Up to 60 min", "Up to 90 min",
                "Up to 120 min", "Up to 180 min");
    }

    private static List<String> ratingOptions() {
        return List.of(TableFilters.ALL, "3.0+", "4.0+", "4.5+");
    }

    private static List<String> availabilityOptions() {
        return List.of(TableFilters.ALL, AVAILABILITY_NOW, AVAILABILITY_UPCOMING);
    }

    private static int parseMaxDuration(String text) {
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }

    private static double parseMinRating(String text) {
        return Double.parseDouble(text.replace("+", ""));
    }

    private static BigDecimal parseWeight(String text) {
        return parsePrice(text);
    }

    private static BigDecimal parsePrice(String text) {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal serviceMinPrice(Service service) {
        return priceRanges.get(service.getId())[0];
    }

    private static LocalTime parseTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static boolean fitsWeight(Service service, BigDecimal weight) {
        return (service.getMinPetWeight() == null || service.getMinPetWeight().compareTo(weight) <= 0)
                && (service.getMaxPetWeight() == null || service.getMaxPetWeight().compareTo(weight) >= 0);
    }

    private boolean hasSlotOn(Service service, LocalDate date) {
        if (date == null) {
            return true;
        }
        LocalTime fromTime = parseTime(timeFilter.getText());
        return service.getTimeSlots().stream().anyMatch(slot ->
                slot.isAvailable()
                        && slot.getStartDateTime().toLocalDate().equals(date)
                        && (fromTime == null || !slot.getStartDateTime().toLocalTime().isBefore(fromTime)));
    }

    private static boolean matchesAvailability(Service service, String mode) {
        if (AVAILABILITY_NOW.equals(mode)) {
            return service.checkAvailability(LocalDateTime.now());
        }
        LocalDateTime now = LocalDateTime.now();
        return service.getTimeSlots().stream()
                .anyMatch(slot -> slot.isAvailable() && slot.getStartDateTime().isAfter(now));
    }

    private double companyRating(Service service) {
        return averageRatings.getOrDefault(service.getCompany().getId(), 0.0);
    }

    private static String searchText(Service service) {
        return String.join(" ",
                service.getName(),
                service.getDescription() == null ? "" : service.getDescription(),
                service.getCompany().getName(),
                service.getCompany().getCity(),
                service.getType().name(),
                locationText(service.getLocation()).toLowerCase(),
                service.getStatus().name()).toLowerCase();
    }

    private static String locationText(ServiceLocation location) {
        return location == ServiceLocation.AT_OWNER_HOME ? LOCATION_AT_OWNER_HOME : LOCATION_AT_COMPANY;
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
                Cards.detailRow("Type", service.getType().name()),
                Cards.detailRow("Location", locationText(service.getLocation())),
                Cards.detailRow("Duration", service.getDurationMinutes() + " min"),
                Cards.detailRow("Species", speciesText(service)),
                Cards.detailRow("Weight", weightText(service)),
                Cards.detailRow("Price", priceText(service)),
                Cards.detailRow("Rating", ratingText(service)),
                Cards.detailRow("Status", service.getStatus().name()));
        right.setAlignment(Pos.TOP_RIGHT);

        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);
        Button bookButton = new Button("Book");
        bookButton.setOnAction(event -> openBooking(service));

        return Cards.card(left, right, new HBox(buttonSpacer, bookButton));
    }

    private void openBooking(Service service) {
        User user = Session.requireUser();
        try {
            SceneManager.showModal("pet-owner/forms/booking.fxml", "Book service",
                    (BookingFormController form) -> {
                        form.setService(service);
                        form.setPets(petRepository.findByOwnerWithReservations(user));
                    });
        } catch (IOException e) {
            Alerts.error("Booking dialog failed to open", e.getMessage());
        }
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

    private String ratingText(Service service) {
        Double rating = averageRatings.get(service.getCompany().getId());
        return rating == null ? "No reviews" : String.format("%.1f", rating);
    }

    private String priceText(Service service) {
        BigDecimal[] range = priceRanges.get(service.getId());
        if (range[0].compareTo(range[1]) == 0) {
            return range[0].toPlainString();
        }
        return range[0].toPlainString() + " - " + range[1].toPlainString();
    }
}
