package cl.duoc.clinica.dao;

import cl.duoc.clinica.model.Especialidad;

import java.util.List;

/** Las especialidades solo se consultan (para llenar la lista desplegable de médicos). */
public interface EspecialidadDAO {

    List<Especialidad> listar();
}
