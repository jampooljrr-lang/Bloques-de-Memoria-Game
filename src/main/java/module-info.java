module com.univalle.bloquesdememoria {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.univalle.bloquesdememoria.controller to javafx.fxml;
    exports com.univalle.bloquesdememoria;
}