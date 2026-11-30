package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.servicio.GestorHospitalario;
import java.util.List;

/**
 * Clase abstracta de la que heredan los roles.
 * PATRON TEMPLATE METHOD: menu() define los pasos fijos (mostrar opciones, leer,
 * ejecutar, capturar errores) y cada rol solo completa sus opciones.
 */
public abstract class Rol {

    protected final GestorHospitalario gestor = GestorHospitalario.getInstancia();
    protected final Consola consola;

    protected Rol(Consola consola) {
        this.consola = consola;
    }

    protected abstract String titulo();

    protected abstract List<String> opciones();

    protected abstract void ejecutar(int opcion);

    public final void menu() {
        int opcion;

        do {
            consola.mostrar("\n--- " + titulo() + " ---");

            List<String> opciones = opciones();

            for (int i = 0; i < opciones.size(); i++) {
                consola.mostrar((i + 1) + ". " + opciones.get(i));
            }

            consola.mostrar("0. Cerrar sesion");

            opcion = consola.leerEntero("Opcion: ", 0, opciones.size());

            if (opcion != 0) {
                try {
                    ejecutar(opcion);
                } catch (HospitalException e) {
                    consola.aviso(e.getMessage());
                }
            }

        } while (opcion != 0);

        consola.mostrar("Sesion cerrada.");
    }

    protected String describir(Cita c) {
        String paciente = gestor.buscarPaciente(c.getPacienteId())
                .map(Paciente::getNombre).orElse("desconocido");
        String medico = gestor.buscarMedico(c.getMedicoId())
                .map(Medico::getNombre).orElse("desconocido");

        return "Cita N. " + c.getId()
                + " | Paciente: " + c.getPacienteId() + " - " + paciente
                + " | Medico: " + c.getMedicoId() + " - " + medico
                + " | Proposito: " + c.getProposito()
                + " | Estado: " + c.getEstado().getEtiqueta()
                + " | Fecha: " + c.getFechaTexto();
    }

    protected void mostrarCitas(List<Cita> citas, String mensajeVacio) {
        if (citas.isEmpty()) {
            consola.mostrar(mensajeVacio);
        } else {
            citas.stream().map(this::describir).forEach(consola::mostrar);
        }
    }
}
