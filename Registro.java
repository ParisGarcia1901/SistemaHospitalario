package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.servicio.GestorHospitalario;

/** Flujos de registro compartidos por el menu principal y el administrador. */
public class Registro {

    private final Consola consola;
    private final GestorHospitalario gestor = GestorHospitalario.getInstancia();

    public Registro(Consola consola) {
        this.consola = consola;
    }

    public void registrarPaciente() {
        consola.mostrar("\n--- REGISTRO DE PACIENTE ---");

        String dni = consola.leerDni();
        String nombre = consola.leerNombreCompleto();
        int edad = consola.leerEntero("Edad: ", 1, 120);
        String telefono = consola.leerTelefono();
        String ubicacion = consola.leerUbicacion();
        String distrito = consola.leerDistrito();
        String clave = consola.leerClave("Cree una clave (minimo 6 caracteres): ");

        try {
            Paciente paciente = gestor.registrarPaciente(
                    dni, nombre, edad, telefono, ubicacion, distrito, clave);

            consola.mostrar("\nPaciente registrado correctamente.");
            consola.mostrar("Su ID de ingreso es: " + paciente.getId());
            consola.mostrar(paciente.datosCompletos());

        } catch (HospitalException e) {
            consola.aviso(e.getMessage());
        }
    }

    public void registrarMedico() {
        consola.mostrar("\n--- REGISTRO DE MEDICO ---");

        String nombre = consola.leerNombreCompleto();
        String especialidad = consola.leerNombre("Especialidad: ");
        String clave = consola.leerClave("Cree una clave (minimo 6 caracteres): ");

        try {
            Medico medico = gestor.registrarMedico(nombre, especialidad, clave);

            consola.mostrar("Medico registrado correctamente.");
            consola.mostrar("Su ID de ingreso es: " + medico.getId());

        } catch (HospitalException e) {
            consola.aviso(e.getMessage());
        }
    }
}
