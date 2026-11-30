package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.Administrador;
import com.mycompany.sistemahospitalario.modelo.EstadoCita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import java.util.List;
import java.util.Map;

public class RolAdministrador extends Rol {

    private final Administrador administrador;
    private final Registro registro;

    public RolAdministrador(Administrador administrador, Consola consola) {
        super(consola);
        this.administrador = administrador;
        this.registro = new Registro(consola);
    }

    @Override
    protected String titulo() {
        return "MENU ADMINISTRADOR: " + administrador.getNombre();
    }

    @Override
    protected List<String> opciones() {
        return List.of(
                "Ver toda la informacion",
                "Ver historial medico",
                "Ver citas de un paciente",
                "Buscar paciente por nombre",
                "Buscar medico por ID",
                "Registrar medico",
                "Agregar registro al historial",
                "Ver reporte estadistico");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> verTodo();
            case 2 -> verHistorial();
            case 3 -> verCitasPaciente();
            case 4 -> buscarPaciente();
            case 5 -> buscarMedico();
            case 6 -> registro.registrarMedico();
            case 7 -> agregarHistorial();
            case 8 -> verReporte();
            default -> consola.aviso("Opcion no disponible.");
        }
    }

    private Paciente elegirPaciente() {
        String id = consola.leerTexto("ID del paciente (0 para cancelar): ");

        if (id.equals("0")) {
            return null;
        }

        return gestor.buscarPaciente(id)
                .orElseThrow(() -> new HospitalException("El ID del paciente no se encuentra registrado."));
    }

    private void verTodo() {
        consola.mostrar("\n=== PACIENTES ===");
        gestor.listarPacientes().stream()
                .map(Paciente::datosCompletos)
                .forEach(consola::mostrar);

        consola.mostrar("\n=== MEDICOS ===");
        gestor.listarMedicos().stream()
                .map(Medico::toString)
                .forEach(consola::mostrar);

        consola.mostrar("\n=== ADMINISTRADORES ===");
        gestor.listarAdministradores().stream()
                .map(Administrador::toString)
                .forEach(consola::mostrar);

        consola.mostrar("\n=== CITAS ===");
        mostrarCitas(gestor.listarCitas(), "No hay citas registradas.");
    }

    private void verHistorial() {
        Paciente paciente = elegirPaciente();

        if (paciente == null) {
            return;
        }

        consola.mostrar("\n--- HISTORIAL MEDICO de " + paciente.getNombre() + " ---");

        if (paciente.getHistorial().getRegistros().isEmpty()) {
            consola.mostrar("Historial medico vacio.");
        } else {
            paciente.getHistorial().getRegistros()
                    .forEach(r -> consola.mostrar("- " + r.fecha() + " | " + r.descripcion()));
        }
    }

    private void verCitasPaciente() {
        Paciente paciente = elegirPaciente();

        if (paciente != null) {
            mostrarCitas(gestor.citasDePaciente(paciente.getId()), "El paciente no tiene citas.");
        }
    }

    private void buscarPaciente() {
        String texto = consola.leerTexto("Nombre o parte del nombre: ");
        List<Paciente> encontrados = gestor.buscarPacientesPorNombre(texto);

        if (encontrados.isEmpty()) {
            consola.aviso("No se encontraron resultados.");
        } else {
            encontrados.stream().map(Paciente::datosCompletos).forEach(consola::mostrar);
        }
    }

    private void buscarMedico() {
        String id = consola.leerTexto("ID del medico (0 para cancelar): ");

        if (id.equals("0")) {
            return;
        }

        gestor.buscarMedico(id).ifPresentOrElse(
                m -> consola.mostrar(m.toString()),
                () -> consola.aviso("El ID del medico no se encuentra registrado."));
    }

    private void agregarHistorial() {
        Paciente paciente = elegirPaciente();

        if (paciente == null) {
            return;
        }

        consola.mostrar("Utilice datos ficticios para la demostracion.");
        String texto = consola.leerTexto("Registro medico: ");

        gestor.agregarHistorial(paciente.getId(), texto);
        consola.mostrar("Historial actualizado correctamente.");
    }

    private void verReporte() {
        Map<EstadoCita, Long> porEstado = gestor.citasPorEstado();

        consola.mostrar("\n--- REPORTE ESTADISTICO ---");
        consola.mostrar("Pacientes registrados: " + gestor.listarPacientes().size());
        consola.mostrar("Medicos registrados: " + gestor.listarMedicos().size());
        consola.mostrar(String.format("Edad promedio de pacientes: %.1f", gestor.edadPromedioPacientes()));

        for (EstadoCita estado : EstadoCita.values()) {
            consola.mostrar("Citas " + estado.getEtiqueta().toLowerCase() + "s: "
                    + porEstado.getOrDefault(estado, 0L));
        }
    }
}
