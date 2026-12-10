package cl.duoc.clinica.model;

/**
 * Interfaz: contrato para todo lo que tiene un valor a cobrar.
 * Cada clase que la implemente decide CÓMO calcula ese valor.
 */
public interface Cobrable {

    /** @return valor en pesos chilenos */
    int calcularValor();
}
