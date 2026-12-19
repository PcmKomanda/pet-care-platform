package app.controller.common;

import app.model.Break;
import app.model.Company;
import app.model.VacationPeriod;
import app.model.WorkHours;
import app.repository.VacationPeriodRepository;
import app.repository.WorkHoursRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractScheduleController {

    protected static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");
    protected static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML protected TableView<WorkHours> workHoursTable;
    @FXML protected TableColumn<WorkHours, String> dayColumn;
    @FXML protected TableColumn<WorkHours, String> startColumn;
    @FXML protected TableColumn<WorkHours, String> endColumn;
    @FXML protected TableColumn<WorkHours, String> breaksColumn;
    @FXML protected TableView<VacationPeriod> vacationTable;
    @FXML protected TableColumn<VacationPeriod, String> vacationStartColumn;
    @FXML protected TableColumn<VacationPeriod, String> vacationEndColumn;

    protected final WorkHoursRepository workHoursRepository = new WorkHoursRepository();
    protected final VacationPeriodRepository vacationRepository = new VacationPeriodRepository();

    protected void setupScheduleColumns() {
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
    }

    protected void loadSchedule(Company company) {
        workHoursTable.setItems(FXCollections.observableArrayList(
                workHoursRepository.findByCompanyWithBreaks(company)));
        vacationTable.setItems(FXCollections.observableArrayList(
                vacationRepository.findByCompany(company)));
    }

    protected static String breaksText(WorkHours workHours) {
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
