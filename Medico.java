package com.mycompany.sistemahospitalario.modelo;

import com.mycompany.sistemahospitalario.util.Validador;

public final class Medico extends Usuario {

    private final String especialidad;

    public Medico(String id, String nombre, String especialidad, Credencial credencial) {
        super(id, nombre, credencial);
        if (!Validador.esNombreValido(especialidad)) {
            throw new HospitalException("Especialidad invalida: solo se permiten letras y espacios.");
        }
        this.especialidad = Validador.limpiar(especialidad);
    }

    public String getEspecialidad() {
        return especialidad;
    }

    @Override
    public String getTipo() {
        return "Medico";
    }

    @Override
    public String toString() {
        return "ID: " + getId() + " | Medico: " + getNombre() + " | Especialidad: " + especialidad;
    }
}
