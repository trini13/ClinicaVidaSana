package cl.duoc.clinica.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase que sabe CÓMO conectarse a MySQL. Es la única que conoce la URL,
 * el usuario y la clave: si algo cambia, se cambia solo aquí.
 */
public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/clinica?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CLAVE = ""; // XAMPP viene sin clave por defecto

    /** Constructor privado: esta clase solo tiene métodos estáticos, no se instancia. */
    private ConexionBD() {
    }

    /** Abre una conexión nueva. Quien la pide es responsable de cerrarla. */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /**
     * Cierra una conexión de forma segura: no hace nada si es null y no lanza
     * excepción si ya estaba cerrada. Los DAO usan try-with-resources, que
     * cierra la conexión automáticamente al terminar cada operación; este
     * método sirve para cerrarla a mano cuando haga falta.
     */
    public static void cerrar(Connection con) {
        if (con == null) {
            return;
        }
        try {
            con.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}