package com.mycompany.sistemahospitalario.modelo;

/** El id del administrador es su nombre de usuario (por ejemplo, "admin"). */
public final class Administrador extends Usuario {

    public Administrador(String usuario, String nombre, Credencial credencial) {
        super(usuario, nombre, credencial);
    }

    @Override
    public String getTipo() {
        return "Administrador";
    }

    @Override
    public String toString() {
        return "Administrador: " + getNombre() + " (usuario: " + getId() + ")";
    }
}
