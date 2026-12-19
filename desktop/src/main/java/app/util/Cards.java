package app.util;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class Cards {

    public static final String CARD_STYLE =
            "-fx-background-color: white; -fx-background-radius: 6; "
                    + "-fx-border-color: #dddddd; -fx-border-radius: 6; -fx-padding: 12;";
    private static final String EMPTY_STYLE = "-fx-font-size: 14px; -fx-text-fill: #888888;";

    private Cards() {
    }

    public static VBox card(Node left, Node right, Node bottom) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox card = new VBox(8.0, new HBox(16.0, left, spacer, right), bottom);
        card.setStyle(CARD_STYLE);
        return card;
    }

    public static HBox detailRow(String label, String value) {
        Label nameLabel = new Label(label + ": ");
        nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        return new HBox(2.0, nameLabel, valueLabel);
    }

    public static Label emptyLabel(String text) {
        Label empty = new Label(text);
        empty.setStyle(EMPTY_STYLE);
        return empty;
    }
}
