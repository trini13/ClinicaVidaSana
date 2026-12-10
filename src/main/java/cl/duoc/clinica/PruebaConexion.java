package cl.duoc.clinica;

import cl.duoc.clinica.exception.CitaDuplicadaException;
import cl.duoc.clinica.model.Cita;
import cl.duoc.clinica.model.Paciente;
import cl.duoc.clinica.model.Profesional;
import cl.duoc.clinica.repository.ClinicaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CLASE TEMPORAL solo para probar el Repository (y con él los DAO).
 * Se ejecuta con el botón verde de IntelliJ (tiene su propio main).
 * Se borra antes de entregar el proyecto.
 */
public class PruebaConexion {

    public static void main(String[] args) {
        ClinicaRepository repo = new ClinicaRepository();

        System.out.println("--- Citas ---");
        List<Cita> citas = repo.listarCitas();
        for (Cita c : citas) {
            System.out.println(c.getFechaHora() + " | " + c.getNombrePaciente()
                    + " con " + c.getProfesional() + " | $" + c.getValor());
        }
        System.out.println("Total: " + citas.size() + " citas, $" + repo.calcularMontoTotal(citas));

        System.out.println("--- Filtro 'ana' ---");
        List<Cita> filtradas = repo.filtrarCitas(citas, "ana");
        System.out.println(filtradas.size() + " cita(s), $" + repo.calcularMontoTotal(filtradas));

        System.out.println("--- Regla de la doble cita ---");
        Paciente luis = repo.listarPacientes().stream()
                .filter(p -> p.getNombre().contains("Luis")).findFirst().orElseThrow();
        Profesional carla = repo.listarProfesionales().stream()
                .filter(p -> p.getNombre().contains("Carla")).findFirst().orElseThrow();

        // La Dra. Carla ya tiene una cita el 2026-12-15 a las 10:00 (dato de prueba)
        Cita repetida = new Cita(luis, carla, LocalDateTime.of(2026, 12, 15, 10, 0), "Prueba");
        try {
            repo.guardarCita(repetida);
            System.out.println("ERROR: la cita repetida se guardó y no debía.");
        } catch (CitaDuplicadaException e) {
            System.out.println("Regla OK, se rechazó: " + e.getMessage());
        }
    }
}
