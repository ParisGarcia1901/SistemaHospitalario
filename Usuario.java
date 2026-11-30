package com.mycompany.sistemahospitalario.modelo;

import com.mycompany.sistemahospitalario.util.Validador;

/** Clase base de todos los usuarios del sistema (herencia). */
public abstract class Usuario implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String nombre;
    private final Credencial credencial;

    protected Usuario(String id, String nombre, Credencial credencial) {
        this.id = id;
        this.credencial = credencial;
        setNombre(nombre);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (!Validador.esNombreValido(nombre)) {
            throw new HospitalException("Nombre invalido: solo se permiten letras y espacios.");
        }
        this.nombre = Validador.limpiar(nombre);
    }

    public boolean validarClave(String clave) {
        return credencial.coincide(clave);
    }

    /** Cada subclase indica que tipo de usuario es (polimorfismo). */
    public abstract String getTipo();
}
