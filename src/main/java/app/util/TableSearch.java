package app.util;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.function.Function;

public final class TableSearch {

    private TableSearch() {
    }

    public static <T> FilteredList<T> bind(TextField searchField, TableView<T> table,
                                           ObservableList<T> items, Function<T, String> rowText) {
        FilteredList<T> filtered = new FilteredList<>(items, item -> true);
        searchField.textProperty().addListener((obs, oldQuery, query) -> {
            String q = query == null ? "" : query.trim().toLowerCase();
            filtered.setPredicate(q.isEmpty()
                    ? item -> true
                    : item -> rowText(item, rowText).contains(q));
        });
        table.setItems(filtered);
        return filtered;
    }

    private static <T> String rowText(T item, Function<T, String> rowText) {
        String text = rowText.apply(item);
        return text == null ? "" : text.toLowerCase();
    }
}
