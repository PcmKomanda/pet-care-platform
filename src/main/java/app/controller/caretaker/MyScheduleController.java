package app.controller.caretaker;

import app.model.Break;
import app.model.Company;
import app.model.User;
import app.model.VacationPeriod;
import app.model.WorkHours;
import app.repository.UserRepository;
import app.repository.VacationPeriodRepository;
import app.repository.WorkHoursRepository;
import app.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class MyScheduleController {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML private Label companyLabel;
    @FXML private TableView<WorkHours> workHoursTable;
    @FXML private TableColumn<WorkHours, String> dayColumn;
    @FXML private TableColumn<WorkHours, String> startColumn;
    @FXML private TableColumn<WorkHours, String> endColumn;
    @FXML private TableColumn<WorkHours, String> breaksColumn;
    @FXML private TableView<VacationPeriod> vacationTable;
    @FXML private TableColumn<VacationPeriod, String> vacationStartColumn;
    @FXML private TableColumn<VacationPeriod, String> vacationEndColumn;

    private final WorkHoursRepository workHoursRepository = new WorkHoursRepository();
    private final VacationPeriodRepository vacationRepository = new VacationPeriodRepository();
    private final UserRepository userRepository = new UserRepository();

    @FXML public void initialize() {
        dayColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDayOfWeek().name()));
        startColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(TIME_FORMAT.format(cell.getValue().getStartTime())));
        endColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(TIME_FORMAT.format(cell.getValue().getEndTime())));
        breaksColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(breaksText(cell.getValue())));

        vacationStartColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_FORMAT.format(cell.getValue().getStartDate())));
        vacationEndColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DATE_FORMAT.format(cell.getValue().getEndDate())));

        User sessionUser = Session.getCurrentUser();
        User user = sessionUser == null
                ? null : userRepository.findByIdWithEmployerCompany(sessionUser.getId());
        Company company = user == null ? null : user.getEmployerCompany();
        if (company == null) {
            return;
        }

        companyLabel.setText("Company: " + company.getName());
        workHoursTable.setItems(
                FXCollections.observableArrayList(workHoursRepository.findByCompanyWithBreaks(company)));
        vacationTable.setItems(
                FXCollections.observableArrayList(vacationRepository.findByCompany(company)));
    }

    private static String breaksText(WorkHours workHours) {
        List<Break> breaks = workHours.getBreaks();
        if (breaks.isEmpty()) {
            return "-";
        }
        return breaks.stream()
                .map(workBreak -> TIME_FORMAT.format(workBreak.getStartTime())
                        + " - " + TIME_FORMAT.format(workBreak.getEndTime()))
                .collect(Collectors.joining(", "));
    }
}
