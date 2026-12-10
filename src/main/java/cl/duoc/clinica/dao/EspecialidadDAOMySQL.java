package cl.duoc.clinica.dao;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.model.Especialidad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación MySQL del DAO de especialidades. */
public class EspecialidadDAOMySQL implements EspecialidadDAO {

    @Override
    public List<Especialidad> listar() {
        String sql = "SELECT id_especialidad, nombre, valor_base FROM especialidad ORDER BY nombre";
        List<Especialidad> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Especialidad(
                        rs.getInt("id_especialidad"),
                        rs.getString("nombre"),
                        rs.getInt("valor_base")));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron listar las especialidades.", e);
        }
        return lista;
    }
}
