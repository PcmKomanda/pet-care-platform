module app {
    requires javafx.controls;
    requires javafx.fxml;

    exports app;
    opens app to javafx.fxml, javafx.graphics;
    exports app.model;
    opens app.model to javafx.fxml, javafx.graphics;
    exports app.enums;
    opens app.enums to javafx.fxml, javafx.graphics;
    exports app.controller;
    opens app.controller to javafx.fxml, javafx.graphics;
}