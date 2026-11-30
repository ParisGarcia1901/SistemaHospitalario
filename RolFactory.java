package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.Administrador;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.modelo.Usuario;

/**
 * PATRON FACTORY: el programa principal no necesita saber que clase de rol
 * crear; la fabrica elige segun el tipo de usuario que inicio sesion.
 */
public final class RolFactory {

    private RolFactory() {
    }

    public static Rol crear(Usuario usuario, Consola consola) {
        if (usuario instanceof Paciente paciente) {
            return new RolPaciente(paciente, consola);
        }

        if (usuario instanceof Medico medico) {
            return new RolMedico(medico, consola);
        }

        if (usuario instanceof Administrador administrador) {
            return new RolAdministrador(administrador, consola);
        }

        throw new IllegalArgumentException("Tipo de usuario desconocido: " + usuario.getTipo());
    }
}
