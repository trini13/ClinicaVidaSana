package cl.duoc.clinica.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Paciente de la clínica. Corresponde a la tabla "paciente".
 */
public class Paciente {

    private int idPaciente;
    private String rut;
    private String nombre;
    private LocalDate fechaNacimiento;
    private String telefono;

    /** Constructor completo: se usa al leer un paciente desde la base de datos. */
    public Paciente(int idPaciente, String rut, String nombre,
                    LocalDate fechaNacimiento, String telefono) {
        this.idPaciente = idPaciente;
        setRut(rut);
        setNombre(nombre);
        setFechaNacimiento(fechaNacimiento);
        setTelefono(telefono);
    }

    /** Sobrecarga del constructor: paciente nuevo, aún sin id (lo genera MySQL). */
    public Paciente(String rut, String nombre, LocalDate fechaNacimiento, String telefono) {
        this(0, rut, nombre, fechaNacimiento, telefono);
    }

    /** Edad del paciente hoy. */
    public int calcularEdad() {
        return calcularEdad(LocalDate.now());
    }

    /** Sobrecarga del método: edad del paciente en una fecha determinada. */
    public int calcularEdad(LocalDate fecha) {
        return Period.between(fechaNacimiento, fecha).getYears();
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }

        rut = rut.trim();

        if (!rut.matches("\\d{7,8}-[0-9kK]")) {
            throw new IllegalArgumentException(
                    "El formato del RUT es inválido."
            );
        }

        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del paciente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede estar vacía ni ser futura.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono es obligatorio.");
        }

        telefono = telefono.trim();

        if (!telefono.matches("\\+?\\d{8,12}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener entre 8 y 12 dígitos (puede empezar con +)."
            );
        }

        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
