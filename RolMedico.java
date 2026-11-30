package com.mycompany.sistemahospitalario.ui;

import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.util.Validador;
import java.time.LocalDateTime;
import java.util.List;

public class RolMedico extends Rol {

    private final Medico medico;

    public RolMedico(Medico medico, Consola consola) {
        super(consola);
        this.medico = medico;
    }

    @Override
    protected String titulo() {
        return "MENU MEDICO: " + medico.getNombre() + " (" + medico.getEspecialidad() + ")";
    }

    @Override
    protected List<String> opciones() {
        return List.of(
                "Ver mis solicitudes",
                "Ver proposito de consulta",
                "Ver datos del paciente",
                "Programar cita",
                "Marcar paciente como atendido");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> mostrarCitas(gestor.citasDeMedico(medico.getId()), "Sin solicitudes.");
            case 2 -> verProposito();
            case 3 -> verDatosPaciente();
            case 4 -> programarCita();
            case 5 -> marcarAtendido();
            default -> consola.aviso("Opcion no disponible.");
        }
    }

    /** Muestra las citas del medico y devuelve la elegida (o null si cancela). */
    private Cita elegirCitaPropia() {
        List<Cita> propias = gestor.citasDeMedico(medico.getId());

        if (propias.isEmpty()) {
            consola.mostrar("No tiene solicitudes registradas.");
            return null;
        }

        mostrarCitas(propias, "");

        int numero = consola.leerEntero("Numero de cita (0 para cancelar): ", 0, Integer.MAX_VALUE);

        if (numero == 0) {
            return null;
        }

        return gestor.buscarCitaDeMedico(medico.getId(), numero)
                .orElseThrow(() -> new HospitalException("Cita inexistente o sin permiso de acceso."));
    }

    private void verProposito() {
        Cita cita = elegirCitaPropia();

        if (cita != null) {
            consola.mostrar("Proposito: " + cita.getProposito());
        }
    }

    private void verDatosPaciente() {
        Cita cita = elegirCitaPropia();

        if (cita != null) {
            gestor.buscarPaciente(cita.getPacienteId())
                    .ifPresent(p -> consola.mostrar(p.datosParaMedico()));
        }
    }

    private void marcarAtendido() {
        Cita cita = elegirCitaPropia();

        if (cita != null) {
            gestor.marcarAtendida(cita.getId(), medico.getId());
            consola.mostrar("Paciente marcado como atendido.");
            consola.mostrar(describir(cita));
        }
    }

    private void programarCita() {
        Cita cita = elegirCitaPropia();

        if (cita == null) {
            return;
        }

        while (true) {
            String entrada = consola.leerTexto(
                    "Fecha y hora (AAAA-MM-DD HH:MM) o 0 para cancelar: ");

            if (entrada.equals("0")) {
                return;
            }

            try {
                LocalDateTime fecha = Validador.parsearFecha(entrada);
                gestor.programarCita(cita.getId(), medico.getId(), fecha);

                consola.mostrar("Cita programada correctamente.");
                consola.mostrar(describir(cita));
                return;

            } catch (HospitalException e) {
                consola.aviso(e.getMessage());
            }
        }
    }
}
