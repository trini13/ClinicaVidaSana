package cl.duoc.clinica.model;

/**
 * Enfermero: hereda de Profesional y además tiene un Turno.
 * Su valor de atención es fijo, con recargo si trabaja de noche.
 */
public class Enfermero extends Profesional {

    private static final int VALOR_BASE = 12000;
    private static final double RECARGO_NOCHE = 0.20;

    private Turno turno;

    public Enfermero(int idProfesional, String rut, String nombre, Turno turno) {
        super(idProfesional, rut, nombre);
        setTurno(turno);
    }

    /** Sobrecarga: enfermero nuevo, sin id. */
    public Enfermero(String rut, String nombre, Turno turno) {
        this(0, rut, nombre, turno);
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        if (turno == null) {
            throw new IllegalArgumentException("El enfermero debe tener un turno.");
        }
        this.turno = turno;
    }

    @Override
    public String getTipo() {
        return "ENFERMERO";
    }

    @Override
    public String getDetalle() {
        return "Enfermería (turno " + turno.name().toLowerCase() + ")";
    }

    /** Polimorfismo: el enfermero cobra un valor fijo, con 20% de recargo en turno noche. */
    @Override
    public int calcularValor() {
        if (turno == Turno.NOCHE) {
            return (int) Math.round(VALOR_BASE * (1 + RECARGO_NOCHE));
        }
        return VALOR_BASE;
    }
}
