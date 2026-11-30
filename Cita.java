package com.mycompany.sistemahospitalario.modelo;

import com.mycompany.sistemahospitalario.util.Validador;
import java.time.LocalDateTime;

public class Cita implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String pacienteId;
    private final String medicoId;
    private final String proposito;
    private EstadoCita estado = EstadoCita.PENDIENTE;
    private LocalDateTime fecha;

    public Cita(int id, String pacienteId, String medicoId, String proposito) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.medicoId = medicoId;
        this.proposito = proposito;
    }

    public int getId() {
        return id;
    }

    public String getPacienteId() {
        return pacienteId;
    }

    public String getMedicoId() {
        return medicoId;
    }

    public String getProposito() {
        return proposito;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    /** Unica forma de cambiar el estado: asi la cita nunca queda "Programada" sin fecha. */
    public void programar(LocalDateTime nuevaFecha) {
        this.fecha = nuevaFecha;
        this.estado = EstadoCita.PROGRAMADA;
    }

    /** El medico indica que el paciente ya fue atendido. Solo una cita programada puede atenderse. */
    public void marcarAtendida() {
        if (estado == EstadoCita.ATENDIDA) {
            throw new HospitalException("El paciente ya fue marcado como atendido.");
        }
        if (estado != EstadoCita.PROGRAMADA) {
            throw new HospitalException("Primero programe la cita para poder marcarla como atendida.");
        }
        this.estado = EstadoCita.ATENDIDA;
    }

    public String getFechaTexto() {
        return fecha == null ? "Sin programar" : fecha.format(Validador.FORMATO_FECHA);
    }
}
