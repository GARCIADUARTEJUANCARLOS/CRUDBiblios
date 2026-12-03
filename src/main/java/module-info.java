module com.example.crudbiblio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.dlsc.formsfx;

    opens com.example.crudbiblio.controlador to javafx.fxml;
    opens com.example.crudbiblio to javafx.fxml;
    opens com.example.crudbiblio.conexion to javafx.fxml;
    opens com.example.crudbiblio.Modelo to javafx.base;

    exports com.example.crudbiblio;
    exports com.example.crudbiblio.controlador;
    exports com.example.crudbiblio.Modelo;
    exports com.example.crudbiblio.conexion;

}
