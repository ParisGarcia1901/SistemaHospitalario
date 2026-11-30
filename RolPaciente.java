package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import java.util.List;

public class RolPaciente extends Rol {

    private final Paciente paciente;

    public RolPaciente(Paciente paciente, Consola consola) {
        super(consola);
        this.paciente = paciente;
    }

    @Override
    protected String titulo() {
        return "MENU PACIENTE: " + paciente.getNombre();
    }

    @Override
    protected List<String> opciones() {
        return List.of(
                "Solicitar cita",
                "Ver mis citas",
                "Ver mis datos personales",
                "Actualizar mis datos");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> solicitarCita();
            case 2 -> mostrarCitas(gestor.citasDePaciente(paciente.getId()),
                    "No tiene citas registradas.");
            case 3 -> consola.mostrar(paciente.datosCompletos());
            case 4 -> actualizarDatos();
            default -> consola.aviso("Opcion no disponible.");
        }
    }

    private void solicitarCita() {
        if (gestor.listarMedicos().isEmpty()) {
            consola.mostrar("No hay medicos disponibles.");
            return;
        }

        consola.mostrar("\n--- MEDICOS DISPONIBLES ---");
        gestor.listarMedicos().stream().map(Medico::toString).forEach(consola::mostrar);

        String idMedico = consola.leerTexto("ID del medico (0 para cancelar): ");

        if (idMedico.equals("0")) {
            return;
        }

        if (gestor.buscarMedico(idMedico).isEmpty()) {
            consola.aviso("El ID del medico no se encuentra registrado.");
            return;
        }

        String motivo = consola.leerTexto("Proposito de la consulta: ");
        Cita cita = gestor.solicitarCita(paciente.getId(), idMedico, motivo);

        consola.mostrar("Solicitud enviada correctamente.");
        consola.mostrar(describir(cita));
    }

    private void actualizarDatos() {
        consola.mostrar("\n--- ACTUALIZAR DATOS ---");

        String nombre = consola.leerNombreCompleto();
        int edad = consola.leerEntero("Edad: ", 1, 120);
        String telefono = consola.leerTelefono();
        String ubicacion = consola.leerUbicacion();
        String distrito = consola.leerDistrito();

        gestor.actualizarPaciente(paciente, nombre, edad, telefono, ubicacion, distrito);
        consola.mostrar("Datos actualizados correctamente.");
    }
}
