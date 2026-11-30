package com.mycompany.sistemahospitalario.modelo;

/**
 * Excepcion propia del dominio: se lanza cuando un dato o una operacion
 * incumple una regla del sistema (dato invalido, duplicado, permiso, etc.).
 * Es no verificada para no llenar el codigo de try/catch intermedios.
 */
public class HospitalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public HospitalException(String mensaje) {
        super(mensaje);
    }
}
