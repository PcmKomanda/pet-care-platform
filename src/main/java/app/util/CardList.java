package app.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;

import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public final class CardList<T> {

    private final TextField searchField;
    private final Pane container;
    private final Function<T, String> rowText;
    private final Function<T, Node> cardFactory;
    private final String emptyText;
    private final List<Filter<T>> filters = new ArrayList<>();
    private List<T> items = List.of();
    private Comparator<T> comparator;

    private CardList(TextField searchField, Pane container, Function<T, String> rowText,
            Function<T, Node> cardFactory, String emptyText) {
        this.searchField = searchField;
        this.container = container;
        this.rowText = rowText;
        this.cardFactory = cardFactory;
        this.emptyText = emptyText;
        searchField.textProperty().addListener((obs, old, query) -> update());
    }

    public static <T> CardList<T> install(TextField searchField, Pane container,
            Function<T, String> rowText, Function<T, Node> cardFactory, String emptyText) {
        return new CardList<>(searchField, container, rowText, cardFactory, emptyText);
    }

    public void setItems(List<T> items) {
        this.items = items;
        update();
    }

    public CardList<T> setComparator(Comparator<T> comparator) {
        this.comparator = comparator;
        update();
        return this;
    }

    public <E extends Enum<E>> CardList<T> addEnumFilter(ComboBox<String> combo, Class<E> type,
            BiPredicate<T, E> matcher) {
        List<String> options = new ArrayList<>(List.of(TableFilters.ALL));
        for (E value : type.getEnumConstants()) {
            options.add(value.toString());
        }
        return addFilter(combo, options, text -> Enum.valueOf(type, text), matcher);
    }

    public <V> CardList<T> addFilter(ComboBox<String> combo, List<String> options,
            Function<String, V> parser, BiPredicate<T, V> matcher) {
        combo.getItems().setAll(options);
        combo.getSelectionModel().selectFirst();
        combo.valueProperty().addListener((obs, old, value) -> update());
        addValueSource(() -> TableFilters.ALL.equals(combo.getValue())
                ? null
                : parser.apply(combo.getValue()), matcher);
        return this;
    }

    /**
     * Adds a filter bound to any observable value; a null value disables the filter.
     */
    public <V> CardList<T> addValueFilter(ObservableValue<V> value, BiPredicate<T, V> matcher) {
        value.addListener((obs, old, newValue) -> update());
        addValueSource(value::getValue, matcher);
        return this;
    }

    /**
     * Adds a filter bound to a text field; blank text or an unparseable value
     * (parser returns null) disables the filter.
     */
    public <V> CardList<T> addTextFieldFilter(TextField field, Function<String, V> parser,
            BiPredicate<T, V> matcher) {
        field.textProperty().addListener((obs, old, newValue) -> update());
        addValueSource(() -> {
            String text = field.getText();
            return text == null || text.isBlank() ? null : parser.apply(text.trim());
        }, matcher);
        return this;
    }

    @SuppressWarnings("unchecked")
    private <V> void addValueSource(Supplier<? extends V> value, BiPredicate<T, V> matcher) {
        filters.add(new Filter<>(() -> value.get(), (BiPredicate<T, Object>) (BiPredicate<T, ?>) matcher));
    }

    private void update() {
        String query = normalize(searchField.getText());
        container.getChildren().clear();
        List<T> matching = new ArrayList<>();
        for (T item : items) {
            if (matches(item, query)) {
                matching.add(item);
            }
        }
        if (comparator != null) {
            matching.sort(comparator);
        }
        for (T item : matching) {
            container.getChildren().add(cardFactory.apply(item));
        }
        if (matching.isEmpty()) {
            container.getChildren().add(Cards.emptyLabel(emptyText));
        }
    }

    private boolean matches(T item, String query) {
        return (query.isEmpty() || normalize(rowText.apply(item)).contains(query))
                && filters.stream().allMatch(filter -> filter.matches(item));
    }

    private static String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }

    private record Filter<T>(Supplier<Object> value, BiPredicate<T, Object> matcher) {

        private boolean matches(T item) {
            Object value = this.value.get();
            return value == null || matcher.test(item, value);
        }
    }
}
