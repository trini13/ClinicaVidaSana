package cl.duoc.clinica.model;

import java.time.LocalDateTime;

/**
 * Cita médica: une a un Paciente con un Profesional en una fecha y hora.
 * Colaboración entre objetos: la cita REFERENCIA a los otros dos objetos.
 */
public class Cita implements Cobrable {

    private int idCita;
    private Paciente paciente;
    private Profesional profesional;
    private LocalDateTime fechaHora;
    private String motivo;

    public Cita(int idCita, Paciente paciente, Profesional profesional,
                LocalDateTime fechaHora, String motivo) {
        this.idCita = idCita;
        setPaciente(paciente);
        setProfesional(profesional);
        setFechaHora(fechaHora);
        setMotivo(motivo);
    }

    /** Sobrecarga: cita nueva, sin id. */
    public Cita(Paciente paciente, Profesional profesional,
                LocalDateTime fechaHora, String motivo) {
        this(0, paciente, profesional, fechaHora, motivo);
    }

    /**
     * Polimorfismo en acción: la cita no sabe si el profesional es médico o
     * enfermero; solo le pide su valor y cada uno responde a su manera.
     */
    @Override
    public int calcularValor() {
        return profesional.calcularValor();
    }

    // ---- Métodos de apoyo para mostrar la cita en la TableView ----

    public String getNombrePaciente() {
        return paciente.getNombre();
    }

    public String getNombreProfesional() {
        return profesional.getNombre();
    }

    public String getDetalleProfesional() {
        return profesional.getDetalle();
    }

    public int getValor() {
        return calcularValor();
    }

    // ---- Getters y setters ----

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("Debe seleccionar un paciente.");
        }
        this.paciente = paciente;
    }

    public Profesional getProfesional() {
        return profesional;
    }

    public void setProfesional(Profesional profesional) {
        if (profesional == null) {
            throw new IllegalArgumentException("Debe seleccionar un profesional.");
        }
        this.profesional = profesional;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        if (fechaHora == null) {
            throw new IllegalArgumentException("Debe indicar la fecha y hora de la cita.");
        }
        this.fechaHora = fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de la cita es obligatorio.");
        }
        this.motivo = motivo.trim();
    }
}
