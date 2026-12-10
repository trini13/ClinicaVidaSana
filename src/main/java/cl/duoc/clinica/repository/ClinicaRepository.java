package cl.duoc.clinica.repository;

import cl.duoc.clinica.dao.CitaDAO;
import cl.duoc.clinica.dao.CitaDAOMySQL;
import cl.duoc.clinica.dao.EspecialidadDAO;
import cl.duoc.clinica.dao.EspecialidadDAOMySQL;
import cl.duoc.clinica.dao.PacienteDAO;
import cl.duoc.clinica.dao.PacienteDAOMySQL;
import cl.duoc.clinica.dao.ProfesionalDAO;
import cl.duoc.clinica.dao.ProfesionalDAOMySQL;
import cl.duoc.clinica.exception.CitaDuplicadaException;
import cl.duoc.clinica.model.Cita;
import cl.duoc.clinica.model.Especialidad;
import cl.duoc.clinica.model.Paciente;
import cl.duoc.clinica.model.Profesional;

import java.util.List;

/**
 * Capa intermedia entre el controlador y los DAO.
 * El controlador SOLO habla con esta clase; nunca toca un DAO directamente.
 * Aquí viven las reglas de negocio (por ejemplo, la de la doble cita).
 */
public class ClinicaRepository {

    private final CitaDAO citaDAO;
    private final PacienteDAO pacienteDAO;
    private final ProfesionalDAO profesionalDAO;
    private final EspecialidadDAO especialidadDAO;

    /** Constructor normal: usa los DAO de MySQL. */
    public ClinicaRepository() {
        this(new CitaDAOMySQL(), new PacienteDAOMySQL(),
                new ProfesionalDAOMySQL(), new EspecialidadDAOMySQL());
    }

    /**
     * Sobrecarga: recibe los DAO desde afuera. Como pide interfaces, se podría
     * pasar otra implementación (por ejemplo una de prueba) sin cambiar esta clase.
     */
    public ClinicaRepository(CitaDAO citaDAO, PacienteDAO pacienteDAO,
                             ProfesionalDAO profesionalDAO, EspecialidadDAO especialidadDAO) {
        this.citaDAO = citaDAO;
        this.pacienteDAO = pacienteDAO;
        this.profesionalDAO = profesionalDAO;
        this.especialidadDAO = especialidadDAO;
    }

    // ================= CITAS =================

    public List<Cita> listarCitas() {
        return citaDAO.listar();
    }

    /**
     * Guarda una cita: si es nueva (id 0) la inserta, y si ya existe la actualiza.
     * REGLA DE NEGOCIO: el profesional no puede tener otra cita a la misma hora.
     *
     * @throws CitaDuplicadaException si el profesional ya está ocupado a esa hora
     */
    public void guardarCita(Cita cita) {
        boolean ocupado = citaDAO.existeCitaProfesional(
                cita.getProfesional().getIdProfesional(),
                cita.getFechaHora(),
                cita.getIdCita()); // se excluye a sí misma al editar
        if (ocupado) {
            throw new CitaDuplicadaException(cita.getProfesional(), cita.getFechaHora());
        }

        if (cita.getIdCita() == 0) {
            citaDAO.insertar(cita);
        } else {
            citaDAO.actualizar(cita);
        }
    }

    public void eliminarCita(int idCita) {
        citaDAO.eliminar(idCita);
    }

    /**
     * Filtro dinámico: deja solo las citas cuyo paciente, profesional o motivo
     * contienen el texto. Trabaja sobre la lista ya cargada (no vuelve a la base
     * de datos), así la tabla responde al instante mientras se escribe.
     */
    public List<Cita> filtrarCitas(List<Cita> citas, String texto) {
        if (texto == null || texto.isBlank()) {
            return citas;
        }
        String buscado = texto.trim().toLowerCase();
        return citas.stream()
                .filter(c -> c.getNombrePaciente().toLowerCase().contains(buscado)
                        || c.getNombreProfesional().toLowerCase().contains(buscado)
                        || c.getMotivo().toLowerCase().contains(buscado))
                .toList();
    }

    /** Suma el valor de las citas recibidas (alimenta la etiqueta de resumen). */
    public int calcularMontoTotal(List<Cita> citas) {
        return citas.stream().mapToInt(Cita::calcularValor).sum();
    }

    // ================= PACIENTES =================

    public List<Paciente> listarPacientes() {
        return pacienteDAO.listar();
    }

    public void guardarPaciente(Paciente paciente) {
        if (paciente.getIdPaciente() == 0) {
            pacienteDAO.insertar(paciente);
        } else {
            pacienteDAO.actualizar(paciente);
        }
    }

    public void eliminarPaciente(int idPaciente) {
        pacienteDAO.eliminar(idPaciente);
    }

    // ================= PROFESIONALES =================

    public List<Profesional> listarProfesionales() {
        return profesionalDAO.listar();
    }

    public void guardarProfesional(Profesional profesional) {
        if (profesional.getIdProfesional() == 0) {
            profesionalDAO.insertar(profesional);
        } else {
            profesionalDAO.actualizar(profesional);
        }
    }

    public void eliminarProfesional(int idProfesional) {
        profesionalDAO.eliminar(idProfesional);
    }

    // ================= ESPECIALIDADES =================

    public List<Especialidad> listarEspecialidades() {
        return especialidadDAO.listar();
    }
}
