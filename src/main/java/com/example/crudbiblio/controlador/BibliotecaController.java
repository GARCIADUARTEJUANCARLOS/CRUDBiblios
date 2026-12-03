package com.example.crudbiblio.controlador;

import com.example.crudbiblio.conexion.ManejadorBibliotecaDB;
import com.example.crudbiblio.Modelo.Libro;
import com.example.crudbiblio.Modelo.Usuario;
import com.example.crudbiblio.Modelo.Prestamo;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class BibliotecaController {
    // TABLA DE LIBROS
    @FXML
    private TableView<Libro> tablaLibros;
    @FXML
    private TableColumn<Libro, Integer> colIdLibro;
    @FXML
    private TableColumn<Libro, String> colTitulo;
    @FXML
    private TableColumn<Libro, String> colAutor;
    @FXML
    private TableColumn<Libro, String> colCategoria;
    @FXML
    private TableColumn<Libro, Boolean> colDisponible;
    @FXML
    private TextField txtTitulo;
    @FXML
    private TextField txtAutor;
    @FXML
    private TextField txtCategoria;

    // TABLA DE USUARIOS
    @FXML
    private TableView<Usuario> tablaUsuarios;
    @FXML
    private TableColumn<Usuario, Integer> colIdUsuario;
    @FXML
    private TableColumn<Usuario, String> colNombre;
    @FXML
    private TableColumn<Usuario, String> colMatricula;
    @FXML
    private TableColumn<Usuario, String> colCorreo;
    @FXML
    private TableColumn<Usuario, String> colRol;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtMatricula;
    @FXML
    private TextField txtCorreoUsuario;
    @FXML
    private PasswordField txtContrasenaUsuario;
    @FXML
    private ComboBox<String> cmbRol;

    // TABLA DE PRESTAMOS
    @FXML
    private TableView<Prestamo> tablaPrestamos;
    @FXML
    private TableColumn<Prestamo, Integer> colIdPrestamo;
    @FXML
    private TableColumn<Prestamo, Integer> colPrestamoUsuario;
    @FXML
    private TableColumn<Prestamo, Integer> colPrestamoLibro;
    @FXML
    private TableColumn<Prestamo, LocalDate> colFechaPrestamo;
    @FXML
    private TableColumn<Prestamo, LocalDate> colFechaLimite;
    @FXML
    private TableColumn<Prestamo, String> colEstado;
    @FXML
    private TextField txtIdUsuarioPrestamo;
    @FXML
    private TextField txtIdLibroPrestamo;
    @FXML
    private DatePicker dpFechaLimite;

    // TABLA DE HISTORIAL
    @FXML
    private TableView<Prestamo> tablaHistorial;
    @FXML
    private TableColumn<Prestamo, String> colHistorialLibro;
    @FXML
    private TableColumn<Prestamo, String> colHistorialAutor;
    @FXML
    private TableColumn<Prestamo, LocalDate> colHistorialFechaPrestamo;
    @FXML
    private TableColumn<Prestamo, LocalDate> colHistorialFechaLimite;
    @FXML
    private TableColumn<Prestamo, LocalDate> colHistorialFechaDevolucion;
    @FXML
    private TableColumn<Prestamo, String> colHistorialEstado;
    @FXML
    private TextField txtBuscarHistorial;

    // INICIALIZACION
    @FXML
    public void initialize() {
        configurarTablaLibros();
        configurarTablaUsuarios();
        configurarTablaPrestamos();
        configurarTablaHistorial();
        cmbRol.setItems(FXCollections.observableArrayList("Estudiante", "Bibliotecario", "Administrador"));
        cmbRol.setValue("Estudiante");
        dpFechaLimite.setValue(LocalDate.now().plusDays(7));
        cargarLibros();
        cargarUsuarios();
        cargarPrestamos();
    }

    // LIBROS
    private void configurarTablaLibros() {
        colIdLibro.setCellValueFactory(new PropertyValueFactory<>("idLibro"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colDisponible.setCellValueFactory(new PropertyValueFactory<>("disponible"));
    }

    private void cargarLibros() {
        tablaLibros.setItems(FXCollections.observableArrayList(ManejadorBibliotecaDB.listarLibros()));
    }

    @FXML
    private void insertarLibro() {
        if (txtTitulo.getText().isBlank() || txtAutor.getText().isBlank() || txtCategoria.getText().isBlank()) {
            mostrarMensaje("Completa todos los campos.");
            return;
        }
        Libro libro = new Libro(
                0,
                txtTitulo.getText(),
                txtAutor.getText(),
                txtCategoria.getText(),
                true);
        if (ManejadorBibliotecaDB.insertarLibro(libro)) {
            mostrarMensaje("Libro registrado correctamente.");
            limpiarCamposLibro();
            cargarLibros();
        } else {
            mostrarMensaje("No se pudo registrar el libro.");
        }
    }

    @FXML
    private void actualizarLibro() {
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un libro de la tabla.");
            return;
        }

        if (txtTitulo.getText().isBlank() || txtAutor.getText().isBlank() || txtCategoria.getText().isBlank()) {
            mostrarMensaje("Completa todos los campos.");
            return;
        }
        seleccionado.setTitulo(txtTitulo.getText());
        seleccionado.setAutor(txtAutor.getText());
        seleccionado.setCategoria(txtCategoria.getText());
        if (ManejadorBibliotecaDB.actualizarLibro(seleccionado)) {
            mostrarMensaje("Libro actualizado correctamente.");
            limpiarCamposLibro();
            cargarLibros();
        } else {
            mostrarMensaje("No se pudo actualizar el libro.");
        }
    }

    @FXML
    private void eliminarLibro() {
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un libro.");
            return;
        }
        if (ManejadorBibliotecaDB.eliminarLibro(seleccionado.getIdLibro())) {
            mostrarMensaje("Libro eliminado correctamente.");
            cargarLibros();
        } else {
            mostrarMensaje("No se pudo eliminar. Puede tener préstamos registrados.");
        }
    }

    @FXML
    private void seleccionarLibro() {
        Libro libro = tablaLibros.getSelectionModel().getSelectedItem();
        if (libro != null) {
            txtTitulo.setText(libro.getTitulo());
            txtAutor.setText(libro.getAutor());
            txtCategoria.setText(libro.getCategoria());
        }
    }

    private void limpiarCamposLibro() {
        txtTitulo.clear();
        txtAutor.clear();
        txtCategoria.clear();
    }

    // USUARIOS
    private void configurarTablaUsuarios() {
        colIdUsuario.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
    }

    private void cargarUsuarios() {
        tablaUsuarios.setItems(FXCollections.observableArrayList(ManejadorBibliotecaDB.listarUsuarios()));
    }

    @FXML
    private void insertarUsuario() {
        if (txtNombre.getText().isBlank() || txtCorreoUsuario.getText().isBlank() || txtContrasenaUsuario.getText().isBlank()) {
            mostrarMensaje("Completa los campos obligatorios.");
            return;
        }

        Usuario usuario = new Usuario(
                0,
                txtNombre.getText(),
                txtMatricula.getText(),
                txtCorreoUsuario.getText(),
                txtContrasenaUsuario.getText(),
                cmbRol.getValue()
        );

        if (ManejadorBibliotecaDB.insertarUsuario(usuario)) {
            mostrarMensaje("Usuario registrado correctamente.");
            limpiarCamposUsuario();
            cargarUsuarios();
        } else {
            mostrarMensaje("No se pudo registrar el usuario.");
        }
    }

    @FXML
    private void seleccionarUsuario() {
        Usuario usuario = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (usuario != null) {
            txtNombre.setText(usuario.getNombre());
            txtMatricula.setText(usuario.getMatricula());
            txtCorreoUsuario.setText(usuario.getCorreo());
            cmbRol.setValue(usuario.getRol());
            txtContrasenaUsuario.clear();
        }
    }

    private void limpiarCamposUsuario() {
        txtNombre.clear();
        txtMatricula.clear();
        txtCorreoUsuario.clear();
        txtContrasenaUsuario.clear();
        cmbRol.setValue("Estudiante");
    }

    // PRESTAMOS
    private void configurarTablaPrestamos() {
        colIdPrestamo.setCellValueFactory(new PropertyValueFactory<>("idPrestamo"));
        colPrestamoUsuario.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colPrestamoLibro.setCellValueFactory(new PropertyValueFactory<>("idLibro"));
        colFechaPrestamo.setCellValueFactory(new PropertyValueFactory<>("fechaPrestamo"));
        colFechaLimite.setCellValueFactory(new PropertyValueFactory<>("fechaLimite"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
    }

    private void cargarPrestamos() {
        tablaPrestamos.setItems(FXCollections.observableArrayList(ManejadorBibliotecaDB.listarPrestamos()));
    }

    @FXML
    private void registrarPrestamo() {
        try {
            int idUsuario = Integer.parseInt(txtIdUsuarioPrestamo.getText());
            System.out.println("ID Usuario enviado: " + idUsuario);
            int idLibro = Integer.parseInt(txtIdLibroPrestamo.getText());
            System.out.println("ID Libro enviado: " + idLibro);
            if (dpFechaLimite.getValue() == null) {
                mostrarMensaje("Selecciona la fecha límite.");
                return;
            }
            boolean resultado = ManejadorBibliotecaDB.registrarPrestamo(idUsuario, idLibro, LocalDate.now(), dpFechaLimite.getValue());

            if (resultado) {
                mostrarMensaje("Préstamo registrado correctamente.");
                txtIdUsuarioPrestamo.clear();
                txtIdLibroPrestamo.clear();
                cargarLibros();
                cargarPrestamos();
            } else {
                mostrarMensaje("No se pudo registrar. Revisa el usuario y la disponibilidad del libro.");
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("Ingresa identificadores numéricos válidos.");
        }
    }

    @FXML
    private void registrarDevolucion() {
        Prestamo prestamo = tablaPrestamos.getSelectionModel().getSelectedItem();

        if (prestamo == null) {
            mostrarMensaje("Selecciona un préstamo.");
            return;
        }
        boolean resultado =
                ManejadorBibliotecaDB.registrarDevolucion(
                        prestamo.getIdPrestamo(),
                        LocalDate.now()
                );
        if (resultado) {
            mostrarMensaje("Devolución registrada correctamente.");
            cargarLibros();
            cargarPrestamos();
        } else {
            mostrarMensaje("No se pudo registrar la devolución.");
        }
    }

    @FXML
    private void renovarPrestamo() {
        Prestamo prestamo = tablaPrestamos.getSelectionModel().getSelectedItem();
        if (prestamo == null) {
            mostrarMensaje("Selecciona un préstamo de la tabla.");
            return;
        }
        boolean resultado = ManejadorBibliotecaDB.renovarPrestamo(prestamo.getIdPrestamo());
        if (resultado) {
            mostrarMensaje("Préstamo renovado correctamente. Se agregaron 7 días a la fecha límite.");
            cargarPrestamos();
        } else {
            mostrarMensaje("No se pudo renovar. El préstamo puede estar devuelto o ya haber sido renovado.");
        }
    }

    // HISTORIAL
    private void configurarTablaHistorial() {
        colHistorialLibro.setCellValueFactory(new PropertyValueFactory<>("tituloLibro"));
        colHistorialAutor.setCellValueFactory(new PropertyValueFactory<>("autorLibro"));
        colHistorialFechaPrestamo.setCellValueFactory(new PropertyValueFactory<>("fechaPrestamo"));
        colHistorialFechaLimite.setCellValueFactory(new PropertyValueFactory<>("fechaLimite"));
        colHistorialFechaDevolucion.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucion"));
        colHistorialEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
    }
    @FXML
    private void buscarHistorial() {
        String matricula = txtBuscarHistorial.getText().trim();
        if (matricula.isBlank()) {
            mostrarMensaje("Ingresa la matrícula del usuario.");
            return;
        }
        Usuario usuarioEncontrado = null;
        for (Usuario usuario : ManejadorBibliotecaDB.listarUsuarios()) {
            if (usuario.getMatricula() != null && usuario.getMatricula().equalsIgnoreCase(matricula)) {
                usuarioEncontrado = usuario;
                break;
            }
        }
        if (usuarioEncontrado == null) {
            mostrarMensaje("No se encontró ningún usuario con esa matrícula.");
            return;
        }
        tablaHistorial.setItems(FXCollections.observableArrayList(ManejadorBibliotecaDB.listarHistorialPorUsuario(usuarioEncontrado.getIdUsuario())));
    }

    // MENSAJES
    private void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("CRUDBiblio");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}