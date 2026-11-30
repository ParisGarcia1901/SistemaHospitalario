package com.mycompany.sistemahospitalario.modelo;

import com.mycompany.sistemahospitalario.util.Seguridad;
import java.security.MessageDigest;

/**
 * Guarda la clave de un usuario de forma segura: solo se conserva la sal y el
 * hash (PBKDF2). La clave original nunca se almacena en texto plano
 * (Ley N.° 29733, principio de seguridad).
 */
public final class Credencial implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private final byte[] sal;
    private final byte[] hash;

    private Credencial(byte[] sal, byte[] hash) {
        this.sal = sal;
        this.hash = hash;
    }

    public static Credencial crear(String claveEnTextoPlano) {
        byte[] sal = Seguridad.generarSal();
        return new Credencial(sal, Seguridad.derivar(claveEnTextoPlano, sal));
    }

    public boolean coincide(String claveIngresada) {
        // isEqual compara en tiempo constante (evita ataques por temporizacion)
        return MessageDigest.isEqual(hash, Seguridad.derivar(claveIngresada, sal));
    }
}
