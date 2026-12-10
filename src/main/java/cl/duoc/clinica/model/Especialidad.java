package cl.duoc.clinica.model;

/**
 * Especialidad médica con su valor base de consulta.
 * Corresponde a la tabla "especialidad".
 */
public class Especialidad {

    private int idEspecialidad;
    private String nombre;
    private int valorBase;

    public Especialidad(int idEspecialidad, String nombre, int valorBase) {
        this.idEspecialidad = idEspecialidad;
        setNombre(nombre);
        setValorBase(valorBase);
    }

    public int getIdEspecialidad() {
        return idEspecialidad;
    }

    public void setIdEspecialidad(int idEspecialidad) {
        this.idEspecialidad = idEspecialidad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la especialidad es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public int getValorBase() {
        return valorBase;
    }

    public void setValorBase(int valorBase) {
        if (valorBase <= 0) {
            throw new IllegalArgumentException("El valor base debe ser mayor que cero.");
        }
        this.valorBase = valorBase;
    }

    /** Se usa para mostrar la especialidad en listas desplegables (ComboBox). */
    @Override
    public String toString() {
        return nombre;
    }
}
