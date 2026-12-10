package cl.duoc.clinica.exception;

import cl.duoc.clinica.model.Profesional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Excepción de la regla de negocio: un profesional no puede tener
 * dos citas en la misma fecha y hora.
 */
public class CitaDuplicadaException extends RuntimeException {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    public CitaDuplicadaException(Profesional profesional, LocalDateTime fechaHora) {
        super(profesional.getNombre() + " ya tiene una cita el " + fechaHora.format(FORMATO) + ".");
    }
}
