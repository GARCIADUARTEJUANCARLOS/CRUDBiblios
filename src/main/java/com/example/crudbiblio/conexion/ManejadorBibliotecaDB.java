package com.example.crudbiblio.conexion;

import com.example.crudbiblio.util.Seguridad;
import com.example.crudbiblio.Modelo.Usuario;
import com.example.crudbiblio.Modelo.Libro;
import com.example.crudbiblio.Modelo.Prestamo;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

public class ManejadorBibliotecaDB {
    private static final String URL = "jdbc:mysql://localhost:3306/crudbiblio";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    // CONEXION A LA BASE DE DATOS
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USUARIO,
                CONTRASENA);
    }

    // METODOS PARA LIBROS

    // Registrar un libro
    public static boolean insertarLibro(Libro libro) {

        String sql = "INSERT INTO libros (titulo, autor, categoria, disponible) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getCategoria());
            ps.setBoolean(4, libro.isDisponible());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar libro: " + e.getMessage());
            return false;
        }
    }

    // Consultar todos los libros
    public static ArrayList<Libro> listarLibros() {

        ArrayList<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros ORDER BY id_libro";
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Libro libro = new Libro(
                        rs.getInt("id_libro"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("categoria"),
                        rs.getBoolean("disponible")
                );

                lista.add(libro);
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar libros: " + e.getMessage());
        }
        return lista;
    }

    // Actualizar un libro
    public static boolean actualizarLibro(Libro libro) {

        String sql = "UPDATE libros SET titulo = ?, autor = ?, "
                + "categoria = ?, disponible = ? WHERE id_libro = ?";
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getCategoria());
            ps.setBoolean(4, libro.isDisponible());
            ps.setInt(5, libro.getIdLibro());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar libro: " + e.getMessage());
            return false;
        }
    }

    // Eliminar un libro
    public static boolean eliminarLibro(int idLibro) {
        String sql = "DELETE FROM libros WHERE id_libro = ?";
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar libro: " + e.getMessage());
            return false;
        }
    }

    // METODOS PARA USUARIOS

    // Registrar un usuario
    public static boolean insertarUsuario(Usuario usuario) {

        String sql = "INSERT INTO usuarios "
                + "(nombre, matricula, correo, contrasena, rol) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            if (usuario.getMatricula() == null
                    || usuario.getMatricula().isBlank()) {
                ps.setNull(2, java.sql.Types.VARCHAR);
            } else {
                ps.setString(2, usuario.getMatricula());
            }
            ps.setString(3, usuario.getCorreo());
            ps.setString(4, Seguridad.encriptarContrasena(usuario.getContrasena()));
            ps.setString(5, usuario.getRol());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }

    // Consultar todos los usuarios
    public static ArrayList<Usuario> listarUsuarios() {

        ArrayList<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id_usuario";
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("matricula"),
                        rs.getString("correo"),
                        rs.getString("contrasena"),
                        rs.getString("rol")
                );
                lista.add(usuario);
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar usuarios: " + e.getMessage());
        }
        return lista;
    }

    // Buscar usuario por correo y contraseña

    public static Usuario autenticarUsuario(String correo, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND contrasena = ?";
        String contrasenaHash = Seguridad.encriptarContrasena(contrasena);
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, contrasenaHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("matricula"),
                            rs.getString("correo"),
                            rs.getString("contrasena"),
                            rs.getString("rol")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al iniciar sesión: " + e.getMessage());
        }
        return null;
    }

    // METODOS PARA PRESTAMOS

    // Consultar todos los préstamos
    public static ArrayList<Prestamo> listarPrestamos() {
        ArrayList<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT * FROM prestamos ORDER BY id_prestamo DESC";
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date fechaDevolucion = rs.getDate("fecha_devolucion");
                Prestamo prestamo = new Prestamo(
                        rs.getInt("id_prestamo"),
                        rs.getInt("id_usuario"),
                        rs.getInt("id_libro"),
                        rs.getDate("fecha_prestamo").toLocalDate(),
                        rs.getDate("fecha_limite").toLocalDate(),
                        fechaDevolucion == null
                                ? null
                                : fechaDevolucion.toLocalDate(),
                        rs.getString("estado")
                );
                lista.add(prestamo);
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar préstamos: " + e.getMessage());
        }
        return lista;
    }

    // Consultar historial de préstamos de una persona
    public static ArrayList<Prestamo> listarHistorialPorUsuario(int idUsuario) {
        ArrayList<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT p.*, u.nombre, u.matricula, " +
                "l.titulo, l.autor " +
                "FROM prestamos p " +
                "INNER JOIN usuarios u ON p.id_usuario = u.id_usuario " +
                "INNER JOIN libros l ON p.id_libro = l.id_libro " +
                "WHERE p.id_usuario = ? " +
                "ORDER BY p.fecha_prestamo DESC";
        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date fechaDevolucion = rs.getDate("fecha_devolucion");
                    Prestamo prestamo = new Prestamo(
                            rs.getInt("id_prestamo"),
                            rs.getInt("id_usuario"),
                            rs.getInt("id_libro"),
                            rs.getDate("fecha_prestamo").toLocalDate(),
                            rs.getDate("fecha_limite").toLocalDate(),
                            fechaDevolucion == null
                                    ? null
                                    : fechaDevolucion.toLocalDate(),
                            rs.getString("estado")
                    );
                    prestamo.setNombreUsuario(rs.getString("nombre"));
                    prestamo.setMatricula(rs.getString("matricula"));
                    prestamo.setTituloLibro(rs.getString("titulo"));
                    prestamo.setAutorLibro(rs.getString("autor"));
                    lista.add(prestamo);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar historial: " + e.getMessage());
        }
        return lista;
    }

    // Registrar un préstamo
    public static boolean registrarPrestamo(
            int idUsuario,
            int idLibro,
            LocalDate fechaPrestamo,
            LocalDate fechaLimite) {

        String consultaLibro =
                "SELECT disponible FROM libros WHERE id_libro = ? FOR UPDATE";
        String insertarPrestamo =
                "INSERT INTO prestamos "
                        + "(id_usuario, id_libro, fecha_prestamo, fecha_limite, estado) "
                        + "VALUES (?, ?, ?, ?, 'Activo')";
        String actualizarLibro =
                "UPDATE libros SET disponible = FALSE WHERE id_libro = ?";
        try (Connection conexion = conectar()) {
            conexion.setAutoCommit(false);
            try {
                // Comprobar disponibilidad del libro
                try (PreparedStatement ps = conexion.prepareStatement(consultaLibro)) {
                    ps.setInt(1, idLibro);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !rs.getBoolean("disponible")) {
                            conexion.rollback();
                            return false;
                        }
                    }
                }

                // Registrar el préstamo
                try (PreparedStatement ps = conexion.prepareStatement(insertarPrestamo)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, idLibro);
                    ps.setDate(3, Date.valueOf(fechaPrestamo));
                    ps.setDate(4, Date.valueOf(fechaLimite));

                    ps.executeUpdate();
                }

                // Marcar el libro como no disponible
                try (PreparedStatement ps = conexion.prepareStatement(actualizarLibro)) {
                    ps.setInt(1, idLibro);
                    ps.executeUpdate();
                }
                conexion.commit();
                return true;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error al registrar préstamo: " + e.getMessage());
            return false;
        }
    }

    // Registrar la devolución de un libro
    public static boolean registrarDevolucion(
            int idPrestamo,
            LocalDate fechaDevolucion) {
        String consultarPrestamo =
                "SELECT id_libro, estado FROM prestamos "
                        + "WHERE id_prestamo = ? FOR UPDATE";
        String actualizarPrestamo =
                "UPDATE prestamos SET fecha_devolucion = ?, estado = 'Devuelto' "
                        + "WHERE id_prestamo = ?";
        String actualizarLibro =
                "UPDATE libros SET disponible = TRUE WHERE id_libro = ?";
        try (Connection conexion = conectar()) {
            conexion.setAutoCommit(false);
            try {
                int idLibro;

                // Buscar el préstamo
                try (PreparedStatement ps = conexion.prepareStatement(consultarPrestamo)) {
                    ps.setInt(1, idPrestamo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"Activo".equals(rs.getString("estado"))) {
                            conexion.rollback();
                            return false;
                        }
                        idLibro = rs.getInt("id_libro");
                    }
                }

                // Actualizar el préstamo
                try (PreparedStatement ps = conexion.prepareStatement(actualizarPrestamo)) {
                    ps.setDate(1, Date.valueOf(fechaDevolucion));
                    ps.setInt(2, idPrestamo);
                    ps.executeUpdate();
                }

                // Volver a marcar el libro como disponible
                try (PreparedStatement ps = conexion.prepareStatement(actualizarLibro)) {
                    ps.setInt(1, idLibro);
                    ps.executeUpdate();
                }
                conexion.commit();
                return true;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error al registrar devolución: " + e.getMessage());
            return false;
        }
    }

    public static boolean renovarPrestamo(int idPrestamo) {
        String sql = "UPDATE prestamos " +
                "SET fecha_limite = DATE_ADD(fecha_limite, INTERVAL 7 DAY), " +
                "renovado = TRUE " +
                "WHERE id_prestamo = ? " +
                "AND estado = 'Activo' " +
                "AND renovado = FALSE";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            int filasActualizadas = ps.executeUpdate();
            return filasActualizadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al renovar préstamo: " + e.getMessage());
            return false;
        }
    }
}