module com.example.examen_doo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.examen_doo to javafx.fxml;
    opens com.example.examen_doo.controller to javafx.fxml;
    opens com.example.examen_doo.model to javafx.base;

    exports com.example.examen_doo;
    exports com.example.examen_doo.controller;
    exports com.example.examen_doo.model;
    exports com.example.examen_doo.dao;
}
