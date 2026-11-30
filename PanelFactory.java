package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Administrador;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.modelo.Usuario;

/** PATRON FACTORY (igual que RolFactory, pero para pantallas graficas). */
final class PanelFactory {

    private PanelFactory() {
    }

    static PanelSesion crear(Usuario usuario, VentanaPrincipal ventana) {
        if (usuario instanceof Paciente paciente) {
            return new PanelPaciente(ventana, paciente);
        }

        if (usuario instanceof Medico medico) {
            return new PanelMedico(ventana, medico);
        }

        if (usuario instanceof Administrador administrador) {
            return new PanelAdministrador(ventana, administrador);
        }

        throw new IllegalArgumentException("Tipo de usuario desconocido: " + usuario.getTipo());
    }
}
