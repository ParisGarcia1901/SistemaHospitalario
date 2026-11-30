package com.mycompany.sistemahospitalario.util;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Proteccion de datos personales (Ley N.° 29733):
 * - Las claves se guardan como hash PBKDF2 con sal, nunca en texto plano.
 * - Los datos sensibles se muestran enmascarados a quien no los necesita completos.
 */
public final class Seguridad {

    private static final int ITERACIONES = 65_536;
    private static final int LONGITUD_HASH_BITS = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Seguridad() {
    }

    public static byte[] generarSal() {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        return sal;
    }

    public static byte[] derivar(String clave, byte[] sal) {
        PBEKeySpec especificacion =
                new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, LONGITUD_HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo proteger la clave.", e);
        } finally {
            especificacion.clearPassword();
        }
    }

    /** 12345678 -> 12***678 */
    public static String enmascararDni(String dni) {
        if (dni == null || dni.length() != 8) {
            return "***";
        }
        return dni.substring(0, 2) + "***" + dni.substring(5);
    }

    /** 987654321 -> 987***321 */
    public static String enmascararTelefono(String telefono) {
        if (telefono == null || telefono.length() < 9) {
            return "***";
        }
        return telefono.substring(0, 3) + "***" + telefono.substring(6);
    }
}
