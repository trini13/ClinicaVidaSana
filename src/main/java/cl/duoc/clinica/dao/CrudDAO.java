package cl.duoc.clinica.dao;

import java.util.List;

/**
 * Interfaz genérica con las 5 operaciones básicas (CRUD) sobre una tabla.
 * La "T" se reemplaza por la clase concreta: CrudDAO<Paciente>, CrudDAO<Cita>...
 */
public interface CrudDAO<T> {

    List<T> listar();

    T buscarPorId(int id);

    void insertar(T objeto);

    void actualizar(T objeto);

    void eliminar(int id);
}
