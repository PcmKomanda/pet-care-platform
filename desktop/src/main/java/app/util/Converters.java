package app.util;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;

import javafx.util.StringConverter;

public final class Converters {

    public static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Converters() {
    }

    public static <T> StringConverter<T> display(Function<T, String> text) {
        return new StringConverter<>() {
            @Override
            public String toString(T item) {
                return text.apply(item);
            }

            @Override
            public T fromString(String string) {
                return null;
            }
        };
    }
}
