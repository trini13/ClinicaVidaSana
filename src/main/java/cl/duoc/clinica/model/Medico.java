package cl.duoc.clinica.model;

/**
 * Médico: hereda de Profesional y además tiene una Especialidad.
 * Su valor de atención es el valor base de su especialidad.
 */
public class Medico extends Profesional {

    private Especialidad especialidad;

    public Medico(int idProfesional, String rut, String nombre, Especialidad especialidad) {
        super(idProfesional, rut, nombre);
        setEspecialidad(especialidad);
    }

    /** Sobrecarga: médico nuevo, sin id. */
    public Medico(String rut, String nombre, Especialidad especialidad) {
        this(0, rut, nombre, especialidad);
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        if (especialidad == null) {
            throw new IllegalArgumentException("El médico debe tener una especialidad.");
        }
        this.especialidad = especialidad;
    }

    @Override
    public String getTipo() {
        return "MEDICO";
    }

    @Override
    public String getDetalle() {
        return especialidad.getNombre();
    }

    /** Polimorfismo: el médico cobra según su especialidad. */
    @Override
    public int calcularValor() {
        return especialidad.getValorBase();
    }
}
