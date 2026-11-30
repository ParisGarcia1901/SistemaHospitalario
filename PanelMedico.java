package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.EstadoCita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.util.Seguridad;
import com.mycompany.sistemahospitalario.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/** Pantalla del medico: ve sus solicitudes, programa citas y marca cuando el paciente fue atendido. */
final class PanelMedico extends PanelSesion {

    private static final long serialVersionUID = 1L;

    private final Medico medico;
    private final DefaultTableModel modelo = Estilo.modelo(
            "N.", "Paciente", "DNI", "Proposito", "Estado", "Fecha");
    private final JTable tabla = Estilo.tabla(modelo);
    private final List<Cita> filas = new ArrayList<>();
    private final JTextArea detalle = new JTextArea();
    private final JLabel resumen = new JLabel(" ");
    private final JButton botonProgramar = new JButton("Programar cita...");
    private final JButton botonAtendido = new JButton("Marcar como atendido");

    PanelMedico(VentanaPrincipal ventana, Medico medico) {
        super(ventana, "Dr(a). " + medico.getNombre(), medico.getEspecialidad() + "  |  ID " + medico.getId());
        this.medico = medico;

        detalle.setEditable(false);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        detalle.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        botonProgramar.addActionListener(e -> programar());
        botonAtendido.addActionListener(e -> marcarAtendido());
        JButton refrescar = new JButton("Actualizar lista");
        refrescar.addActionListener(e -> actualizar());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(botonProgramar);
        botones.add(botonAtendido);
        botones.add(refrescar);

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(botones, BorderLayout.WEST);
        arriba.add(resumen, BorderLayout.EAST);

        JScrollPane panelDetalle = new JScrollPane(detalle);
        panelDetalle.setBorder(BorderFactory.createTitledBorder("Detalle de la solicitud seleccionada"));

        tabla.setPreferredScrollableViewportSize(new java.awt.Dimension(600, 230));
        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tabla), panelDetalle);
        division.setResizeWeight(0.6);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(division, BorderLayout.CENTER);
        setContenido(panel);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarSeleccion();
            }
        });

        actualizar();
    }

    private Cita citaSeleccionada() {
        int fila = tabla.getSelectedRow();
        return fila >= 0 && fila < filas.size() ? filas.get(fila) : null;
    }

    private void actualizar() {
        int numeroSeleccionado = citaSeleccionada() == null ? -1 : citaSeleccionada().getId();

        filas.clear();
        modelo.setRowCount(0);
        long pendientes = 0;
        long programadas = 0;
        long atendidas = 0;

        for (Cita c : gestor.citasDeMedico(medico.getId())) {
            filas.add(c);
            Paciente p = gestor.buscarPaciente(c.getPacienteId()).orElse(null);
            modelo.addRow(new Object[] {
                c.getId(),
                p == null ? "desconocido" : p.getNombre(),
                p == null ? "-" : Seguridad.enmascararDni(p.getDni()),
                c.getProposito(),
                c.getEstado().getEtiqueta(),
                c.getFechaTexto()});

            switch (c.getEstado()) {
                case PENDIENTE -> pendientes++;
                case PROGRAMADA -> programadas++;
                case ATENDIDA -> atendidas++;
            }
        }

        resumen.setText("Pendientes: " + pendientes + "   Programadas: " + programadas
                + "   Atendidas: " + atendidas);

        for (int i = 0; i < filas.size(); i++) {
            if (filas.get(i).getId() == numeroSeleccionado) {
                tabla.setRowSelectionInterval(i, i);
                break;
            }
        }
        actualizarSeleccion();
    }

    private void actualizarSeleccion() {
        Cita cita = citaSeleccionada();

        botonProgramar.setEnabled(cita != null && cita.getEstado() != EstadoCita.ATENDIDA);
        botonAtendido.setEnabled(cita != null && cita.getEstado() == EstadoCita.PROGRAMADA);

        if (cita == null) {
            detalle.setText("Seleccione una solicitud de la lista.");
            return;
        }

        String datosPaciente = gestor.buscarPaciente(cita.getPacienteId())
                .map(Paciente::datosParaMedico).orElse("Paciente desconocido");
        detalle.setText(datosPaciente + "\n\nProposito: " + cita.getProposito()
                + "\nEstado: " + cita.getEstado().getEtiqueta()
                + "\nFecha: " + cita.getFechaTexto());
    }

    private void programar() {
        Cita cita = citaSeleccionada();
        if (cita == null) {
            return;
        }

        Date inicial = Date.from(LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0)
                .withNano(0).atZone(ZoneId.systemDefault()).toInstant());
        JSpinner selector = new JSpinner(new SpinnerDateModel(inicial, null, null,
                java.util.Calendar.MINUTE));
        selector.setEditor(new JSpinner.DateEditor(selector, "yyyy-MM-dd HH:mm"));

        JPanel formulario = new JPanel(new BorderLayout(0, 6));
        formulario.add(new JLabel("Fecha y hora de la cita (AAAA-MM-DD HH:MM):"), BorderLayout.NORTH);
        formulario.add(selector, BorderLayout.CENTER);

        while (true) {
            int respuesta = JOptionPane.showConfirmDialog(this, formulario, "Programar cita N. " + cita.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (respuesta != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                LocalDateTime fecha = ((Date) selector.getValue()).toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDateTime().withSecond(0).withNano(0);
                gestor.programarCita(cita.getId(), medico.getId(),
                        Validador.parsearFecha(fecha.format(Validador.FORMATO_FECHA)));
                actualizar();
                return;
            } catch (HospitalException e) {
                Estilo.mostrarError(this, e.getMessage() + " Corrija la fecha e intentelo nuevamente.");
            }
        }
    }

    private void marcarAtendido() {
        Cita cita = citaSeleccionada();
        if (cita == null) {
            return;
        }

        String nombre = gestor.buscarPaciente(cita.getPacienteId())
                .map(Paciente::getNombre).orElse("el paciente");
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Confirma que " + nombre + " ya fue atendido (cita N. " + cita.getId() + ")?",
                "Marcar como atendido", JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            gestor.marcarAtendida(cita.getId(), medico.getId());
            actualizar();
        } catch (HospitalException e) {
            Estilo.mostrarError(this, e.getMessage());
        }
    }
}
