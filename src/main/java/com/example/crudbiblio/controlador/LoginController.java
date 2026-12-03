package com.example.crudbiblio.controlador;

import com.example.crudbiblio.conexion.ManejadorBibliotecaDB;
import com.example.crudbiblio.Modelo.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField txtCorreo;
    @FXML
    private PasswordField txtContrasena;
    @FXML
    private void iniciarSesion() {
        String correo = txtCorreo.getText();
        String contrasena = txtContrasena.getText();
        if (correo.isBlank() || contrasena.isBlank()) {
            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Campos vacíos",
                    "Ingresa tu correo y contraseña."
            );
            return;
        }
        Usuario usuario = ManejadorBibliotecaDB.autenticarUsuario(correo, contrasena);
        if (usuario != null) {
            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    "Bienvenido",
                    "Inicio de sesión correcto. Bienvenido " + usuario.getNombre()
            );
            abrirBiblioteca();
        } else {
            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Acceso denegado",
                    "El correo o la contraseña son incorrectos."
            );
        }
    }
    private void abrirBiblioteca() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/crudbiblio/vista/biblioteca-view.fxml"));
            Parent root = loader.load();
            Stage escenario = (Stage) txtCorreo.getScene().getWindow();
            escenario.setScene(new Scene(root));
            escenario.setTitle("CRUDBiblio - Biblioteca");
            escenario.setResizable(true);
            escenario.centerOnScreen();
        } catch (IOException e) {
            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo abrir la ventana de biblioteca: " + e.getMessage()
            );
        }
    }

    private void mostrarMensaje(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
