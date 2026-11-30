package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.HospitalException;
import com.mycompany.sistemahospitalario.modelo.Medico;
import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.servicio.GestorHospitalario;
import com.mycompany.sistemahospitalario.util.Validador;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Ventanas de registro de paciente y de medico. */
final class DialogoRegistro {

    private DialogoRegistro() {
    }

    static void registrarPaciente(Component padre) {
        GestorHospitalario gestor = GestorHospitalario.getInstancia();
        JDialog dialogo = crearDialogo(padre, "Registro de paciente");
        FormularioPaciente formulario = new FormularioPaciente(FormularioPaciente.Modo.REGISTRO);

        JButton registrar = new JButton("Registrar");
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dialogo.dispose());

        registrar.addActionListener(e -> {
            if (!formulario.validar()) {
                return;
            }
            try {
                Paciente paciente = gestor.registrarPaciente(
                        formulario.getDni(), formulario.getNombre(), formulario.getEdad(),
                        formulario.getTelefono(), formulario.getDireccion(),
                        formulario.getDistrito(), formulario.getClave());
                dialogo.dispose();
                Estilo.mostrarInfo(padre, "Paciente registrado correctamente.<br>"
                        + "Ya puede ingresar con su DNI <b>" + paciente.getDni()
                        + "</b> y su clave.");
            } catch (HospitalException ex) {
                if (ex.getMessage().contains("DNI")) {
                    formulario.mostrarErrorDni(ex.getMessage());
                }
                formulario.mostrarResumen(ex.getMessage());
            }
        });

        armar(dialogo, "Registro de paciente", formulario, registrar, cancelar);
    }

    static void registrarMedico(Component padre) {
        GestorHospitalario gestor = GestorHospitalario.getInstancia();
        JDialog dialogo = crearDialogo(padre, "Registro de medico");

        JTextField nombre = new JTextField(22);
        JTextField especialidad = new JTextField(22);
        JPasswordField clave = new JPasswordField(22);
        JPasswordField repetir = new JPasswordField(22);
        JLabel error = Estilo.etiquetaError();

        JPanel formulario = new JPanel(new GridBagLayout());
        String[] titulos = {"Nombres y apellidos", "Especialidad", "Clave (minimo 6)", "Repetir clave"};
        javax.swing.JComponent[] campos = {nombre, especialidad, clave, repetir};

        for (int i = 0; i < titulos.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.insets = new Insets(6, 4, 0, 4);
            c.gridx = 0;
            c.anchor = GridBagConstraints.EAST;
            formulario.add(new JLabel(titulos[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            formulario.add(campos[i], c);
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = titulos.length;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 4, 0, 4);
        formulario.add(error, c);

        JButton registrar = new JButton("Registrar");
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dialogo.dispose());

        registrar.addActionListener(e -> {
            String nombreTexto = nombre.getText().trim();
            String especialidadTexto = especialidad.getText().trim();
            String clave1 = new String(clave.getPassword());

            String problema = null;
            if (!Validador.esNombreValido(nombreTexto) || !nombreTexto.contains(" ")) {
                problema = "Nombre invalido: escriba nombres y apellidos, solo letras y espacios.";
            } else if (!Validador.esNombreValido(especialidadTexto)) {
                problema = "Especialidad invalida: solo letras y espacios.";
            } else if (!Validador.esClaveValida(clave1)) {
                problema = "La clave debe tener al menos 6 caracteres.";
            } else if (!clave1.equals(new String(repetir.getPassword()))) {
                problema = "Las claves no coinciden.";
            }

            if (problema != null) {
                error.setText("<html><body style='width:300px'>" + problema
                        + " Corrija e intentelo nuevamente.</body></html>");
                dialogo.pack();
                return;
            }

            try {
                Medico medico = gestor.registrarMedico(nombreTexto, especialidadTexto, clave1);
                dialogo.dispose();
                Estilo.mostrarInfo(padre, "Medico registrado correctamente.<br>"
                        + "Su ID de ingreso es: <b>" + medico.getId() + "</b>");
            } catch (HospitalException ex) {
                error.setText("<html><body style='width:300px'>" + ex.getMessage() + "</body></html>");
                dialogo.pack();
            }
        });

        armar(dialogo, "Registro de medico", formulario, registrar, cancelar);
    }

    private static JDialog crearDialogo(Component padre, String titulo) {
        return new JDialog(SwingUtilities.getWindowAncestor(padre), titulo,
                JDialog.ModalityType.APPLICATION_MODAL);
    }

    private static void armar(JDialog dialogo, String titulo, Component formulario,
                              JButton aceptar, JButton cancelar) {
        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        contenido.add(Estilo.titulo(titulo), BorderLayout.NORTH);
        contenido.add(formulario, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(cancelar);
        botones.add(aceptar);
        contenido.add(botones, BorderLayout.SOUTH);

        dialogo.setContentPane(contenido);
        dialogo.getRootPane().setDefaultButton(aceptar);
        dialogo.pack();
        dialogo.setLocationRelativeTo(dialogo.getOwner());
        dialogo.setVisible(true);
    }
}
