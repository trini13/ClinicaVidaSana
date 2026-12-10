package cl.duoc.clinica;

import javafx.application.Application;

/**
 * Punto de entrada del programa. Existe separada de {@link App} para que
 * JavaFX arranque bien desde IntelliJ IDEA sin configuración adicional.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
