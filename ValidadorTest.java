package com.mycompany.sistemahospitalario.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.sistemahospitalario.modelo.HospitalException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ValidadorTest {

    @Test
    void telefonoDebeTenerNueveDigitos() {
        assertTrue(Validador.esTelefonoValido("987654321"));
        assertFalse(Validador.esTelefonoValido("98765432"));
        assertFalse(Validador.esTelefonoValido("98765432a"));
    }

    @Test
    void nombreAceptaLetrasConTildesYRechazaNumeros() {
        assertTrue(Validador.esNombreValido("Jose Peña"));
        assertFalse(Validador.esNombreValido("Ana123"));
        assertFalse(Validador.esNombreValido("   "));
    }

    @Test
    void normalizarIgnoraTildesMayusculasYEspacios() {
        assertEquals("jose pena", Validador.normalizar("  JOSÉ   Peña "));
    }

    @Test
    void parsearFechaAceptaFormatoCorrecto() {
        assertEquals(LocalDateTime.of(2030, 5, 20, 14, 30),
                Validador.parsearFecha("2030-05-20 14:30"));
    }

    @Test
    void parsearFechaRechazaFechaInexistente() {
        assertThrows(HospitalException.class, () -> Validador.parsearFecha("2030-02-31 10:00"));
        assertThrows(HospitalException.class, () -> Validador.parsearFecha("20/05/2030"));
    }
}
