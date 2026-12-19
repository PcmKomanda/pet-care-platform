package app.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public final class TableFilters<T> {

    public static final String ALL = "All";

    private final TextField searchField;
    private final FilteredList<T> visibleItems;
    private final Function<T, String> rowText;
    private final List<Filter<T, ?>> filters = new ArrayList<>();

    private TableFilters(TextField searchField, FilteredList<T> visibleItems,
            Function<T, String> rowText) {
        this.searchField = searchField;
        this.visibleItems = visibleItems;
        this.rowText = rowText;
        searchField.textProperty().addListener((obs, old, query) -> update());
    }

    public static <T> TableFilters<T> install(TextField searchField, TableView<T> table,
            ObservableList<T> items, Function<T, String> rowText) {
        FilteredList<T> visible = new FilteredList<>(items, item -> true);
        table.setItems(visible);
        return new TableFilters<>(searchField, visible, rowText);
    }

    public <E extends Enum<E>> TableFilters<T> addEnumFilter(ComboBox<String> combo, Class<E> type,
            BiPredicate<T, E> matcher) {
        List<String> options = new ArrayList<>(List.of(ALL));
        for (E value : type.getEnumConstants()) {
            options.add(value.toString());
        }
        return addFilter(combo, options, text -> Enum.valueOf(type, text), matcher);
    }

    public TableFilters<T> addBooleanFilter(ComboBox<String> combo, BiPredicate<T, Boolean> matcher) {
        return addFilter(combo, List.of(ALL, "true", "false"), Boolean::valueOf, matcher);
    }

    public <V> TableFilters<T> addFilter(ComboBox<String> combo, List<String> options,
            Function<String, V> parser, BiPredicate<T, V> matcher) {
        combo.getItems().setAll(options);
        combo.getSelectionModel().selectFirst();
        combo.valueProperty().addListener((obs, old, value) -> update());
        filters.add(new Filter<>(combo, parser, matcher));
        return this;
    }

    private void update() {
        String query = normalize(searchField.getText());
        visibleItems.setPredicate(item ->
                matchesSearch(item, query) && filters.stream().allMatch(f -> f.matches(item)));
    }

    private boolean matchesSearch(T item, String query) {
        return query.isEmpty() || normalize(rowText.apply(item)).contains(query);
    }

    private static String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }

    private record Filter<T, V>(ComboBox<String> combo, Function<String, V> parser,
            BiPredicate<T, V> matcher) {

        private boolean matches(T item) {
            String selected = combo.getValue();
            return ALL.equals(selected) || matcher.test(item, parser.apply(selected));
        }
    }
}
