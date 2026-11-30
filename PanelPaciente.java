package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Cita;
import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

final class PanelPaciente extends PanelSesion {

    private static final long serialVersionUID = 1L;

    private final Paciente paciente;
    private final DefaultTableModel modeloCitas = Estilo.modelo(
            "N.", "Medico", "Especialidad", "Proposito", "Estado", "Fecha");

    PanelPaciente(VentanaPrincipal ventana, Paciente paciente) {
        super(ventana, "Paciente: " + paciente.getNombre(), "DNI " + paciente.getDni());
        this.paciente = paciente;

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Mis citas", crearPestanaCitas());
        pestanas.addTab("Mis datos", crearPestanaDatos());
        setContenido(pestanas);

        actualizarCitas();
    }

    private JPanel crearPestanaCitas() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        panel.add(new JScrollPane(Estilo.tabla(modeloCitas)), BorderLayout.CENTER);

        JButton solicitar = new JButton("Solicitar cita");
        solicitar.addActionListener(e -> solicitarCita());
        JButton refrescar = new JButton("Actualizar lista");
        refrescar.addActionListener(e -> actualizarCitas());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(solicitar);
        botones.add(refrescar);
        panel.add(botones, BorderLayout.NORTH);

        JLabel ayuda = new JLabel("Estado: Pendiente (esperando al medico) > Programada (tiene fecha) > "
                + "Atendida (el medico confirmo su atencion).");
        panel.add(ayuda, BorderLayout.SOUTH);
        return panel;
    }

    private void actualizarCitas() {
        modeloCitas.setRowCount(0);
        for (Cita c : gestor.citasDePaciente(paciente.getId())) {
            Medico medico = gestor.buscarMedico(c.getMedicoId()).orElse(null);
            modeloCitas.addRow(new Object[] {
                c.getId(),
                medico == null ? "desconocido" : medico.getNombre(),
                medico == null ? "-" : medico.getEspecialidad(),
                c.getProposito(),
                c.getEstado().getEtiqueta(),
                c.getFechaTexto()});
        }
    }

    private void solicitarCita() {
        if (gestor.listarMedicos().isEmpty()) {
            Estilo.mostrarInfo(this, "No hay medicos disponibles.");
            return;
        }

        JComboBox<Medico> medicos = new JComboBox<>(gestor.listarMedicos().toArray(new Medico[0]));
        medicos.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> lista,
                    Object valor, int indice, boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor instanceof Medico m) {
                    setText(m.getId() + " - " + m.getNombre() + " (" + m.getEspecialidad() + ")");
                }
                return this;
            }
        });

        JTextArea proposito = new JTextArea(4, 30);
        proposito.setLineWrap(true);
        proposito.setWrapStyleWord(true);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(new JLabel("Medico:"));
        formulario.add(medicos);
        formulario.add(javax.swing.Box.createRigidArea(new Dimension(0, 8)));
        formulario.add(new JLabel("Proposito de la consulta:"));
        formulario.add(new JScrollPane(proposito));

        while (true) {
            int respuesta = JOptionPane.showConfirmDialog(this, formulario, "Solicitar cita",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (respuesta != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                Medico elegido = (Medico) medicos.getSelectedItem();
                gestor.solicitarCita(paciente.getId(), elegido.getId(), proposito.getText());
                actualizarCitas();
                Estilo.mostrarInfo(this, "Solicitud enviada correctamente.");
                return;
            } catch (HospitalException e) {
                Estilo.mostrarError(this, e.getMessage() + " Corrija la informacion e intentelo nuevamente.");
            }
        }
    }

    private JPanel crearPestanaDatos() {
        FormularioPaciente formulario = new FormularioPaciente(FormularioPaciente.Modo.ACTUALIZACION);
        formulario.cargar(paciente);

        JButton guardar = new JButton("Guardar cambios");
        guardar.addActionListener(e -> {
            if (!formulario.validar()) {
                return;
            }
            try {
                gestor.actualizarPaciente(paciente, formulario.getNombre(), formulario.getEdad(),
                        formulario.getTelefono(), formulario.getDireccion(), formulario.getDistrito());
                Estilo.mostrarInfo(this, "Datos actualizados correctamente.");
                actualizarCitas();
            } catch (HospitalException ex) {
                formulario.mostrarResumen(ex.getMessage());
            }
        });

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(guardar);

        JPanel interior = new JPanel(new BorderLayout(0, 8));
        interior.add(formulario, BorderLayout.CENTER);
        interior.add(botones, BorderLayout.SOUTH);
        interior.add(new JLabel("Su DNI no se puede modificar."), BorderLayout.NORTH);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(interior);
        return panel;
    }
}
