package app.util;

import app.repository.JpaRepository;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;

import java.util.function.BiConsumer;

public final class TableEditing {

    private TableEditing() {
    }

    public static <T> void editableText(TableColumn<T, String> column, JpaRepository<T> repository,
                                        BiConsumer<T, String> setter) {
        column.setCellFactory(TextFieldTableCell.forTableColumn());
        column.setOnEditCommit(event -> commit(event, repository, setter));
    }

    @SafeVarargs
    public static <T, V> void editableComboBox(TableColumn<T, V> column, JpaRepository<T> repository,
                                               BiConsumer<T, V> setter, V... values) {
        column.setCellFactory(ComboBoxTableCell.forTableColumn(values));
        column.setOnEditCommit(event -> commit(event, repository, setter));
    }

    private static <T, V> void commit(TableColumn.CellEditEvent<T, V> event,
                                      JpaRepository<T> repository, BiConsumer<T, V> setter) {
        T row = event.getRowValue();
        try {
            setter.accept(row, event.getNewValue());
            repository.update(row);
        } catch (RuntimeException e) {
            Alerts.error("Change rejected", e.getMessage());
        }
        event.getTableView().refresh();
    }
}
