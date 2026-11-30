package com.mycompany.sistemahospitalario.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.sistemahospitalario.modelo.Credencial;
import org.junit.jupiter.api.Test;

class SeguridadTest {

    @Test
    void laCredencialReconoceLaClaveCorrecta() {
        Credencial credencial = Credencial.crear("clave123");

        assertTrue(credencial.coincide("clave123"));
        assertFalse(credencial.coincide("clave124"));
    }

    @Test
    void elHashNoGuardaLaClaveEnTextoPlano() {
        byte[] sal = Seguridad.generarSal();
        byte[] hash = Seguridad.derivar("clave123", sal);

        assertFalse(new String(hash).contains("clave123"));
        assertEquals(32, hash.length);
    }

    @Test
    void dosCredencialesDeLaMismaClaveUsanSalDistinta() {
        byte[] hash1 = Seguridad.derivar("clave123", Seguridad.generarSal());
        byte[] hash2 = Seguridad.derivar("clave123", Seguridad.generarSal());

        assertFalse(java.util.Arrays.equals(hash1, hash2));
    }

    @Test
    void elTelefonoSeEnmascara() {
        assertEquals("987***321", Seguridad.enmascararTelefono("987654321"));
    }
}
