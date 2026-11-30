package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Paciente;
import com.mycompany.sistemahospitalario.modelo.Usuario;
import com.mycompany.sistemahospitalario.servicio.GestorHospitalario;
import com.mycompany.sistemahospitalario.util.Validador;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.Timer;

/** Pantalla de inicio de sesion. Los pacientes entran con su DNI. */
final class PanelLogin extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int MAX_INTENTOS = 3;
    private static final int SEGUNDOS_BLOQUEO = 15;

    private final GestorHospitalario gestor = GestorHospitalario.getInstancia();
    private final VentanaPrincipal ventana;

    private final JTextField campoId = new JTextField(20);
    private final JPasswordField campoClave = new JPasswordField(20);
    private final JLabel mensaje = Estilo.etiquetaError();
    private final JButton botonIngresar = new JButton("Ingresar");

    private int intentosFallidos;

    PanelLogin(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new GridBagLayout());
        setBackground(Estilo.FONDO);

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC9D6E6)),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(4, 0, 4, 0);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = Estilo.titulo("Sistema Hospitalario");
        titulo.setForeground(Estilo.AZUL);
        c.gridy = 0;
        tarjeta.add(titulo, c);

        c.gridy = 1;
        tarjeta.add(new JLabel("Prototipo academico - datos ficticios"), c);

        c.gridy = 2;
        c.insets = new Insets(18, 0, 2, 0);
        tarjeta.add(new JLabel("DNI (paciente) o ID de usuario (medico / administrador)"), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 4, 0);
        tarjeta.add(campoId, c);

        c.gridy = 4;
        c.insets = new Insets(8, 0, 2, 0);
        tarjeta.add(new JLabel("Clave"), c);
        c.gridy = 5;
        c.insets = new Insets(0, 0, 4, 0);
        tarjeta.add(campoClave, c);

        c.gridy = 6;
        c.insets = new Insets(6, 0, 6, 0);
        tarjeta.add(mensaje, c);

        c.gridy = 7;
        tarjeta.add(botonIngresar, c);

        JButton registrarPaciente = new JButton("Registrarme como paciente");
        JButton registrarMedico = new JButton("Registrarme como medico");
        JPanel registros = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        registros.setOpaque(false);
        registros.add(registrarPaciente);
        registros.add(registrarMedico);
        c.gridy = 8;
        c.insets = new Insets(12, 0, 0, 0);
        tarjeta.add(registros, c);

        add(tarjeta);

        botonIngresar.addActionListener(e -> ingresar());
        campoId.addActionListener(e -> campoClave.requestFocusInWindow());
        campoClave.addActionListener(e -> ingresar());
        registrarPaciente.addActionListener(e -> DialogoRegistro.registrarPaciente(this));
        registrarMedico.addActionListener(e -> DialogoRegistro.registrarMedico(this));
    }

    private void ingresar() {
        String entrada = campoId.getText().trim();
        String clave = new String(campoClave.getPassword());

        if (entrada.isEmpty() || clave.isEmpty()) {
            mensaje.setText("Ingrese su DNI o ID de usuario y su clave.");
            return;
        }

        // Si solo escribio numeros, es un DNI y debe tener exactamente 8 digitos.
        if (entrada.matches("[0-9]+") && !Validador.esDniValido(entrada)) {
            mensaje.setText("<html><body style='width:300px'>"
                    + Paciente.MENSAJE_DNI_INVALIDO + "</body></html>");
            campoId.requestFocusInWindow();
            campoId.selectAll();
            return;
        }

        Optional<Usuario> usuario = gestor.autenticar(entrada, clave);

        if (usuario.isPresent()) {
            intentosFallidos = 0;
            mensaje.setText(" ");
            campoId.setText("");
            campoClave.setText("");
            ventana.iniciarSesion(usuario.get());
            return;
        }

        intentosFallidos++;
        campoClave.setText("");

        if (intentosFallidos >= MAX_INTENTOS) {
            bloquear();
        } else {
            // Mensaje unico: no revela si fallo el ID o la clave.
            mensaje.setText("ID/DNI o clave incorrectos (intento " + intentosFallidos
                    + " de " + MAX_INTENTOS + "). Corrija e intentelo nuevamente.");
        }
    }

    private void bloquear() {
        botonIngresar.setEnabled(false);
        int[] restante = {SEGUNDOS_BLOQUEO};
        mensaje.setText("Demasiados intentos fallidos. Espere " + restante[0] + " segundos.");

        Timer timer = new Timer(1000, null);
        timer.addActionListener(e -> {
            restante[0]--;
            if (restante[0] <= 0) {
                timer.stop();
                intentosFallidos = 0;
                botonIngresar.setEnabled(true);
                mensaje.setText(" ");
            } else {
                mensaje.setText("Demasiados intentos fallidos. Espere " + restante[0] + " segundos.");
            }
        });
        timer.start();
    }
}
