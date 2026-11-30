package com.mycompany.sistemahospitalario.modelo;

/** Estados posibles de una cita (reemplaza los textos sueltos "Pendiente"/"Programada"). */
public enum EstadoCita {
    PENDIENTE("Pendiente"),
    PROGRAMADA("Programada"),
    ATENDIDA("Atendida");

    private final String etiqueta;

    EstadoCita(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
