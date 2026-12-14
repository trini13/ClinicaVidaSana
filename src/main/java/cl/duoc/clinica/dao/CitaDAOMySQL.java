package cl.duoc.clinica.dao;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.model.Cita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL del DAO de citas.
 * Una sola consulta con JOIN trae la cita junto con su paciente y su profesional.
 */
public class CitaDAOMySQL implements CitaDAO {

    private static final String SELECT_BASE =
            "SELECT c.id_cita, c.fecha_hora, c.motivo, "
                    + PacienteDAOMySQL.COLUMNAS + ", " + ProfesionalDAOMySQL.COLUMNAS
                    + " FROM cita c"
                    + " JOIN paciente pa ON pa.id_paciente = c.id_paciente"
                    + " JOIN profesional pr ON pr.id_profesional = c.id_profesional"
                    + " LEFT JOIN especialidad e ON e.id_especialidad = pr.id_especialidad";

    /** Arma la cita reutilizando los mapeadores del paciente y del profesional. */
    private Cita mapear(ResultSet rs) throws SQLException {
        return new Cita(
                rs.getInt("id_cita"),
                PacienteDAOMySQL.mapear(rs),
                ProfesionalDAOMySQL.mapear(rs),
                rs.getTimestamp("fecha_hora").toLocalDateTime(),
                rs.getString("motivo"));
    }

    @Override
    public List<Cita> listar() {
        String sql = SELECT_BASE + " ORDER BY c.fecha_hora";
        List<Cita> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron listar las citas.", e);
        }
        return lista;
    }

    @Override
    public Cita buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE c.id_cita = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar la cita.", e);
        }
    }

    @Override
    public void insertar(Cita c) {
        String sql = "INSERT INTO cita (id_paciente, id_profesional, fecha_hora, motivo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getPaciente().getIdPaciente());
            ps.setInt(2, c.getProfesional().getIdProfesional());
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaHora()));
            ps.setString(4, c.getMotivo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se guardó la cita: la base de datos no insertó ninguna fila.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setIdCita(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar la cita.", e);
        }
    }

    @Override
    public void actualizar(Cita c) {
        String sql = "UPDATE cita SET id_paciente = ?, id_profesional = ?, fecha_hora = ?, motivo = ? "
                + "WHERE id_cita = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getPaciente().getIdPaciente());
            ps.setInt(2, c.getProfesional().getIdProfesional());
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaHora()));
            ps.setString(4, c.getMotivo());
            ps.setInt(5, c.getIdCita());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se actualizó la cita: no existe un registro con ese id.");
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar la cita.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM cita WHERE id_cita = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se eliminó la cita: no existe un registro con ese id.");
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar la cita.", e);
        }
    }

    @Override
    public boolean existeCitaProfesional(int idProfesional, LocalDateTime fechaHora, int idCitaExcluida) {
        String sql = "SELECT COUNT(*) FROM cita WHERE id_profesional = ? AND fecha_hora = ? AND id_cita <> ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProfesional);
            ps.setTimestamp(2, Timestamp.valueOf(fechaHora));
            ps.setInt(3, idCitaExcluida);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar la disponibilidad del profesional.", e);
        }
    }
}
