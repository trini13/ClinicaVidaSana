package cl.duoc.clinica.dao;

import cl.duoc.clinica.model.Cita;

import java.time.LocalDateTime;

/** Contrato de acceso a datos para citas. */
public interface CitaDAO extends CrudDAO<Cita> {

    /**
     * Indica si el profesional ya tiene una cita en esa fecha y hora.
     * Sirve para la regla de negocio "no se puede agendar dos veces lo mismo".
     *
     * @param idCitaExcluida id de la cita que se está editando (se ignora a sí misma);
     *                       usar 0 si es una cita nueva
     */
    boolean existeCitaProfesional(int idProfesional, LocalDateTime fechaHora, int idCitaExcluida);
}
