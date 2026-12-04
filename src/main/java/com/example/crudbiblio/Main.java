package com.example.crudbiblio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage escenario) throws Exception {
        URL ruta = getClass().getResource(
                "/com/example/crudbiblio/vista/login-view.fxml"
        );
        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró login-view.fxml en resources."
            );
        }
        FXMLLoader loader = new FXMLLoader(ruta);
        Scene escena = new Scene(loader.load());
        escenario.setTitle("CRUDBiblio - Sistema de Biblioteca");
        escenario.setScene(escena);
        escenario.setResizable(true);
        escenario.setWidth(1000);
        escenario.setHeight(700);
        escenario.centerOnScreen();
        escenario.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
