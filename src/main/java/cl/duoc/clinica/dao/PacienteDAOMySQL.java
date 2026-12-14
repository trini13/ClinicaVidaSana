package cl.duoc.clinica.dao;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.model.Paciente;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implementación MySQL del DAO de pacientes. */
public class PacienteDAOMySQL implements PacienteDAO {

    /**
     * Columnas del paciente con alias (pa_...). Se reutilizan en CitaDAOMySQL
     * para armar el paciente dentro de una consulta con JOIN.
     */
    static final String COLUMNAS =
            "pa.id_paciente AS pa_id, pa.rut AS pa_rut, pa.nombre AS pa_nombre, "
                    + "pa.fecha_nacimiento AS pa_nac, pa.telefono AS pa_tel";

    /** Convierte la fila actual del ResultSet en un objeto Paciente. */
    static Paciente mapear(ResultSet rs) throws SQLException {
        return new Paciente(
                rs.getInt("pa_id"),
                rs.getString("pa_rut"),
                rs.getString("pa_nombre"),
                rs.getDate("pa_nac").toLocalDate(),
                rs.getString("pa_tel"));
    }

    @Override
    public List<Paciente> listar() {
        String sql = "SELECT " + COLUMNAS + " FROM paciente pa ORDER BY pa.nombre";
        List<Paciente> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron listar los pacientes.", e);
        }
        return lista;
    }

    @Override
    public Paciente buscarPorId(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM paciente pa WHERE pa.id_paciente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el paciente.", e);
        }
    }

    @Override
    public void insertar(Paciente p) {
        String sql = "INSERT INTO paciente (rut, nombre, fecha_nacimiento, telefono) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setDate(3, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(4, p.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se guardó el paciente: la base de datos no insertó ninguna fila.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setIdPaciente(keys.getInt(1)); // el objeto queda con el id que generó MySQL
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("Ya existe un paciente con el RUT " + p.getRut() + ".", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el paciente.", e);
        }
    }

    @Override
    public void actualizar(Paciente p) {
        String sql = "UPDATE paciente SET rut = ?, nombre = ?, fecha_nacimiento = ?, telefono = ? "
                + "WHERE id_paciente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setDate(3, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(4, p.getTelefono());
            ps.setInt(5, p.getIdPaciente());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se actualizó el paciente: no existe un registro con ese id.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("Ya existe otro paciente con el RUT " + p.getRut() + ".", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el paciente.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM paciente WHERE id_paciente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se eliminó el paciente: no existe un registro con ese id.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("No se puede eliminar: el paciente tiene citas asociadas.", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el paciente.", e);
        }
    }
}