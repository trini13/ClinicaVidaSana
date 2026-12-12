package cl.duoc.clinica.util;

import java.util.regex.Pattern;

/**
 * Validaciones de formato para los formularios.
 * Son métodos estáticos: se usan sin crear objetos (Validador.rutConFormatoValido(...)).
 */
public final class Validador {

    /** 7 u 8 dígitos, guion y dígito verificador (0-9 o K). Ej: 12345678-5 */
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dkK]$");

    /** Entre 8 y 12 dígitos, con un + opcional al inicio. Ej: +56911111111 */
    private static final Pattern TELEFONO = Pattern.compile("^\\+?\\d{8,12}$");

    private Validador() {
    }

    public static boolean rutConFormatoValido(String rut) {
        return rut != null && RUT.matcher(rut.trim()).matches();
    }

    public static boolean telefonoValido(String telefono) {
        return telefono != null && TELEFONO.matcher(telefono.trim()).matches();
    }
}
