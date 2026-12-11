module com.example.examen_doo {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.examen_doo to javafx.fxml;
    exports com.example.examen_doo;
}