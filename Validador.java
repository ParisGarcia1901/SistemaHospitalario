package com.mycompany.sistemahospitalario.util;

import com.mycompany.sistemahospitalario.modelo.HospitalException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Reglas de validacion en un solo lugar. Son funciones puras (sin entrada ni
 * salida por consola), por eso son faciles de probar con JUnit.
 */
public final class Validador {

    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private Validador() {
    }

    /** Quita tildes, espacios repetidos y mayusculas para comparar textos. */
    public static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    /** Quita espacios sobrantes sin cambiar tildes ni mayusculas. */
    public static String limpiar(String texto) {
        return texto.trim().replaceAll("\\s+", " ");
    }

    public static boolean esNombreValido(String texto) {
        return texto != null && !texto.isBlank() && texto.matches("[\\p{L} ]+");
    }

    /** DNI peruano: exactamente 8 digitos. */
    public static boolean esDniValido(String dni) {
        return dni != null && dni.matches("[0-9]{8}");
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && telefono.matches("[0-9]{9}");
    }

    public static boolean esEdadValida(int edad) {
        return edad >= 1 && edad <= 120;
    }

    public static boolean esUbicacionValida(String ubicacion) {
        return ubicacion != null
                && ubicacion.trim().length() >= 5
                && ubicacion.matches(".*\\p{L}.*");
    }

    public static boolean esDistritoValido(String distrito) {
        return distrito != null && distrito.trim().matches("[\\p{L} ]{2,}");
    }

    public static boolean esClaveValida(String clave) {
        return clave != null && clave.length() >= 6;
    }

    public static LocalDateTime parsearFecha(String texto) {
        try {
            return LocalDateTime.parse(texto.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new HospitalException("Fecha invalida. Utilice el formato AAAA-MM-DD HH:MM.");
        }
    }
}
