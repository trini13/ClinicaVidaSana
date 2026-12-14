package cl.duoc.clinica.dao;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.model.Enfermero;
import cl.duoc.clinica.model.Especialidad;
import cl.duoc.clinica.model.Medico;
import cl.duoc.clinica.model.Profesional;
import cl.duoc.clinica.model.Turno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Implementación MySQL del DAO de profesionales (médicos y enfermeros en una sola tabla). */
public class ProfesionalDAOMySQL implements ProfesionalDAO {

    /** Columnas del profesional y de su especialidad, con alias (pr_... y e_...). */
    static final String COLUMNAS =
            "pr.id_profesional AS pr_id, pr.rut AS pr_rut, pr.nombre AS pr_nombre, "
                    + "pr.tipo AS pr_tipo, pr.turno AS pr_turno, "
                    + "e.id_especialidad AS e_id, e.nombre AS e_nombre, e.valor_base AS e_valor";

    /** Tablas necesarias: LEFT JOIN porque un enfermero no tiene especialidad. */
    static final String TABLAS =
            "profesional pr LEFT JOIN especialidad e ON e.id_especialidad = pr.id_especialidad";

    /**
     * Convierte la fila actual en un Medico o un Enfermero según la columna "tipo".
     * Aquí es donde la tabla única se transforma en la herencia de Java.
     */
    static Profesional mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("pr_id");
        String rut = rs.getString("pr_rut");
        String nombre = rs.getString("pr_nombre");
        String tipo = rs.getString("pr_tipo");

        if ("MEDICO".equals(tipo)) {
            Especialidad esp = new Especialidad(
                    rs.getInt("e_id"), rs.getString("e_nombre"), rs.getInt("e_valor"));
            return new Medico(id, rut, nombre, esp);
        }
        return new Enfermero(id, rut, nombre, Turno.valueOf(rs.getString("pr_turno")));
    }

    @Override
    public List<Profesional> listar() {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLAS + " ORDER BY pr.nombre";
        List<Profesional> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron listar los profesionales.", e);
        }
        return lista;
    }

    @Override
    public Profesional buscarPorId(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLAS + " WHERE pr.id_profesional = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el profesional.", e);
        }
    }

    /**
     * Rellena los 4 primeros parámetros (rut, nombre, id_especialidad, turno).
     * Un médico deja el turno en NULL y un enfermero deja la especialidad en NULL.
     */
    private void asignarDatos(PreparedStatement ps, Profesional p) throws SQLException {
        ps.setString(1, p.getRut());
        ps.setString(2, p.getNombre());
        if (p instanceof Medico m) {
            ps.setInt(3, m.getEspecialidad().getIdEspecialidad());
            ps.setNull(4, Types.VARCHAR);
        } else if (p instanceof Enfermero en) {
            ps.setNull(3, Types.INTEGER);
            ps.setString(4, en.getTurno().name());
        }
    }

    @Override
    public void insertar(Profesional p) {
        String sql = "INSERT INTO profesional (rut, nombre, id_especialidad, turno, tipo) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarDatos(ps, p);
            ps.setString(5, p.getTipo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se guardó el profesional: la base de datos no insertó ninguna fila.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setIdProfesional(keys.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("Ya existe un profesional con el RUT " + p.getRut() + ".", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el profesional.", e);
        }
    }

    @Override
    public void actualizar(Profesional p) {
        String sql = "UPDATE profesional SET rut = ?, nombre = ?, id_especialidad = ?, turno = ? "
                + "WHERE id_profesional = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, p);
            ps.setInt(5, p.getIdProfesional());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se actualizó el profesional: no existe un registro con ese id.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("Ya existe otro profesional con el RUT " + p.getRut() + ".", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el profesional.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM profesional WHERE id_profesional = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se eliminó el profesional: no existe un registro con ese id.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("No se puede eliminar: el profesional tiene citas asociadas.", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el profesional.", e);
        }
    }
}