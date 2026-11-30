package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Administrador;
import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.EstadoCita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.modelo.HistorialMedico;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

final class PanelAdministrador extends PanelSesion {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel modeloPacientes = Estilo.modelo(
            "ID", "DNI", "Nombre", "Edad", "Telefono", "Direccion", "Distrito");
    private final DefaultTableModel modeloMedicos = Estilo.modelo("ID", "Nombre", "Especialidad");
    private static final List<String> COLUMNAS_CITAS = List.of(
            "N.", "DNI paciente", "Paciente", "Medico", "Especialidad", "Proposito", "Estado", "Fecha");

    private final DefaultTableModel modeloCitas = Estilo.modelo(COLUMNAS_CITAS.toArray(new String[0]));
    private final JTextField busqueda = new JTextField(20);
    private final JComboBox<String> pacientesHistorial = new JComboBox<>();
    private final JTextArea historial = new JTextArea();
    private final JTextField nuevoRegistro = new JTextField(24);
    private final JSpinner fechaRegistro = new JSpinner(
            new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JLabel resumenReporte = new JLabel(" ");
    private final GraficoBarras graficoEstados = new GraficoBarras("Citas por estado",
            List.of(Estilo.AMBAR, Estilo.AZUL, Estilo.VERDE));
    private final GraficoTorta graficoMedicos = new GraficoTorta("Citas por medico", Estilo.PALETA);
    private final GraficoBarras graficoDistritos = new GraficoBarras("Pacientes por distrito", Estilo.PALETA);
    private final GraficoBarras graficoEdades = new GraficoBarras("Pacientes por rango de edad",
            List.of(new Color(0x16A0A0)));

    private final Administrador administrador;

    PanelAdministrador(VentanaPrincipal ventana, Administrador administrador) {
        super(ventana, "Administrador: " + administrador.getNombre(), "Usuario " + administrador.getId());
        this.administrador = administrador;

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Pacientes", crearPestanaPacientes());
        pestanas.addTab("Medicos", crearPestanaMedicos());
        pestanas.addTab("Citas", tablaConMargen(modeloCitas));
        pestanas.addTab("Historial medico", crearPestanaHistorial());
        pestanas.addTab("Reporte", crearPestanaReporte());
        pestanas.addChangeListener(e -> actualizarTodo());
        setContenido(pestanas);

        actualizarTodo();
    }

    private static JPanel tablaConMargen(DefaultTableModel modelo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(new JScrollPane(Estilo.tabla(modelo)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPestanaPacientes() {
        JButton buscar = new JButton("Buscar por nombre");
        buscar.addActionListener(e -> actualizarPacientes());
        JButton todos = new JButton("Ver todos");
        todos.addActionListener(e -> {
            busqueda.setText("");
            actualizarPacientes();
        });
        busqueda.addActionListener(e -> actualizarPacientes());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Nombre:"));
        barra.add(busqueda);
        barra.add(buscar);
        barra.add(todos);

        JPanel panel = tablaConMargen(modeloPacientes);
        panel.add(barra, BorderLayout.NORTH);
        return panel;
    }

    private JPanel crearPestanaMedicos() {
        JButton registrar = new JButton("Registrar medico...");
        registrar.addActionListener(e -> {
            DialogoRegistro.registrarMedico(this);
            actualizarMedicos();
        });

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(registrar);

        JPanel panel = tablaConMargen(modeloMedicos);
        panel.add(barra, BorderLayout.NORTH);
        return panel;
    }

    private JPanel crearPestanaHistorial() {
        historial.setEditable(false);
        historial.setLineWrap(true);
        historial.setWrapStyleWord(true);

        pacientesHistorial.addActionListener(e -> mostrarHistorial());

        JButton agregar = new JButton("Agregar registro");
        agregar.addActionListener(e -> agregarRegistro());

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Paciente:"));
        arriba.add(pacientesHistorial);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fechaRegistro.setEditor(new JSpinner.DateEditor(fechaRegistro, "yyyy-MM-dd"));
        abajo.add(new JLabel("Fecha (editable):"));
        abajo.add(fechaRegistro);
        abajo.add(new JLabel("Registro (datos ficticios):"));
        abajo.add(nuevoRegistro);
        abajo.add(agregar);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(new JScrollPane(historial), BorderLayout.CENTER);
        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPestanaReporte() {
        resumenReporte.setFont(resumenReporte.getFont().deriveFont(Font.BOLD, 14f));

        JPanel graficos = new JPanel(new GridLayout(2, 2, 10, 10));
        for (JPanel grafico : List.of(graficoEstados, graficoMedicos, graficoDistritos, graficoEdades)) {
            grafico.setBorder(BorderFactory.createLineBorder(new Color(0xC9D6E6)));
            graficos.add(grafico);
        }

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(resumenReporte, BorderLayout.NORTH);
        panel.add(graficos, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarTodo() {
        actualizarPacientes();
        actualizarMedicos();
        actualizarCitas();
        actualizarCombo();
        actualizarReporte();
    }

    private void actualizarPacientes() {
        modeloPacientes.setRowCount(0);
        String texto = busqueda.getText().trim();
        List<Paciente> lista = texto.isEmpty()
                ? gestor.listarPacientes() : gestor.buscarPacientesPorNombre(texto);

        for (Paciente p : lista) {
            modeloPacientes.addRow(new Object[] {p.getId(), p.getDni(), p.getNombre(), p.getEdad(),
                p.getTelefono(), p.getUbicacion(), p.getDistrito()});
        }
    }

    private void actualizarMedicos() {
        modeloMedicos.setRowCount(0);
        for (Medico m : gestor.listarMedicos()) {
            modeloMedicos.addRow(new Object[] {m.getId(), m.getNombre(), m.getEspecialidad()});
        }
    }

    /** Filas de la tabla de citas. */
    private List<List<Object>> filasCitas() {
        List<List<Object>> filas = new ArrayList<>();
        for (Cita c : gestor.listarCitas()) {
            Paciente paciente = gestor.buscarPaciente(c.getPacienteId()).orElse(null);
            Medico medico = gestor.buscarMedico(c.getMedicoId()).orElse(null);
            filas.add(List.of(
                    c.getId(),
                    paciente == null ? "-" : paciente.getDni(),
                    paciente == null ? "desconocido" : paciente.getNombre(),
                    medico == null ? "desconocido" : medico.getNombre(),
                    medico == null ? "-" : medico.getEspecialidad(),
                    c.getProposito(),
                    c.getEstado().getEtiqueta(),
                    c.getFechaTexto()));
        }
        return filas;
    }

    private void actualizarCitas() {
        modeloCitas.setRowCount(0);
        filasCitas().forEach(fila -> modeloCitas.addRow(fila.toArray()));
    }

    private void actualizarCombo() {
        Object elegido = pacientesHistorial.getSelectedItem();
        pacientesHistorial.removeAllItems();
        for (Paciente p : gestor.listarPacientes()) {
            pacientesHistorial.addItem(p.getId() + " - " + p.getNombre());
        }
        if (elegido != null) {
            pacientesHistorial.setSelectedItem(elegido);
        }
        mostrarHistorial();
    }

    private Paciente pacienteElegido() {
        Object elegido = pacientesHistorial.getSelectedItem();
        if (elegido == null) {
            return null;
        }
        String id = elegido.toString().split(" - ")[0];
        return gestor.buscarPaciente(id).orElse(null);
    }

    private void mostrarHistorial() {
        Paciente paciente = pacienteElegido();
        if (paciente == null) {
            historial.setText("No hay pacientes registrados.");
        } else if (paciente.getHistorial().getRegistros().isEmpty()) {
            historial.setText("Historial medico vacio.");
        } else {
            StringBuilder texto = new StringBuilder();
            paciente.getHistorial().getRegistros().stream()
                    .sorted(Comparator.comparing(HistorialMedico.Registro::fecha))
                    .forEach(r -> texto.append("- ").append(r.fecha()).append(" | ")
                            .append(r.descripcion()).append('\n'));
            historial.setText(texto.toString());
        }
    }

    private void agregarRegistro() {
        Paciente paciente = pacienteElegido();
        if (paciente == null) {
            Estilo.mostrarError(this, "Seleccione un paciente.");
            return;
        }
        try {
            LocalDate fecha = ((Date) fechaRegistro.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            gestor.agregarHistorial(administrador, paciente.getId(), nuevoRegistro.getText(), fecha);
            nuevoRegistro.setText("");
            mostrarHistorial();
        } catch (HospitalException e) {
            Estilo.mostrarError(this, e.getMessage() + " Corrija la informacion e intentelo nuevamente.");
        }
    }

    private void actualizarReporte() {
        resumenReporte.setText(String.format(
                "Pacientes: %d     Medicos: %d     Citas: %d     Edad promedio: %.1f anios",
                gestor.listarPacientes().size(), gestor.listarMedicos().size(),
                gestor.listarCitas().size(), gestor.edadPromedioPacientes()));

        Map<EstadoCita, Long> porEstado = gestor.citasPorEstado();
        Map<String, Long> estados = new LinkedHashMap<>();
        for (EstadoCita estado : EstadoCita.values()) {
            estados.put(estado.getEtiqueta(), porEstado.getOrDefault(estado, 0L));
        }

        graficoEstados.actualizar(estados);
        graficoMedicos.actualizar(gestor.citasPorMedico());
        graficoDistritos.actualizar(gestor.pacientesPorDistrito());
        graficoEdades.actualizar(gestor.pacientesPorRangoEdad());
    }
}
