package cl.duoc.clinica.model;

/**
 * Clase ABSTRACTA: representa a cualquier profesional de la clínica.
 * No se puede hacer "new Profesional()", solo de sus hijas (Medico, Enfermero).
 * Implementa la interfaz Cobrable, pero deja el cálculo a cada hija.
 */
public abstract class Profesional implements Cobrable {

    private int idProfesional;
    private String rut;
    private String nombre;

    protected Profesional(int idProfesional, String rut, String nombre) {
        this.idProfesional = idProfesional;
        setRut(rut);
        setNombre(nombre);
    }

    /** Sobrecarga: profesional nuevo, sin id todavía. */
    protected Profesional(String rut, String nombre) {
        this(0, rut, nombre);
    }

    /** Cada hija indica su tipo tal como se guarda en la base: "MEDICO" o "ENFERMERO". */
    public abstract String getTipo();

    /** Cada hija entrega un detalle propio (especialidad o turno) para mostrar en pantalla. */
    public abstract String getDetalle();

    public int getIdProfesional() {
        return idProfesional;
    }

    public void setIdProfesional(int idProfesional) {
        this.idProfesional = idProfesional;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del profesional es obligatorio.");
        }
        this.rut = rut.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del profesional es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre + " - " + getDetalle();
    }
}
