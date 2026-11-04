module app {
    requires javafx.controls;
    requires javafx.fxml;

    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires jbcrypt;

    requires java.sql;

    exports app;
    opens app to javafx.fxml, javafx.graphics;
    exports app.model;
    opens app.model to javafx.fxml, javafx.graphics, org.hibernate.orm.core;
    exports app.enums;
    opens app.enums to javafx.fxml, javafx.graphics;
    exports app.controller;
    opens app.controller to javafx.fxml, javafx.graphics;
    exports app.repository;
    exports app.controller.admin;
    opens app.controller.admin to javafx.fxml, javafx.graphics;
    exports app.controller.admin.forms;
    opens app.controller.admin.forms to javafx.fxml, javafx.graphics;
    exports app.controller.shell;
    opens app.controller.shell to javafx.fxml, javafx.graphics;
    exports app.controller.companymanager;
    opens app.controller.companymanager to javafx.fxml, javafx.graphics;
    exports app.controller.companymanager.forms;
    opens app.controller.companymanager.forms to javafx.fxml, javafx.graphics;
    exports app.controller.petowner;
    opens app.controller.petowner to javafx.fxml, javafx.graphics;
    exports app.controller.petowner.forms;
    opens app.controller.petowner.forms to javafx.fxml, javafx.graphics;
    exports app.controller.common;
    opens app.controller.common to javafx.fxml, javafx.graphics;
    exports app.controller.caretaker;
    opens app.controller.caretaker to javafx.fxml, javafx.graphics;
    exports app.controller.caretaker.forms;
    opens app.controller.caretaker.forms to javafx.fxml, javafx.graphics;
}