package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.Usuario;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Ventana unica del programa: alterna entre el inicio de sesion y la pantalla del rol. */
public final class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String LOGIN = "login";
    private static final String SESION = "sesion";

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private PanelSesion sesionActual;

    private VentanaPrincipal() {
        super("Sistema Hospitalario - Prototipo academico (datos ficticios)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1000, 650);
        setLocationRelativeTo(null);

        contenedor.add(new PanelLogin(this), LOGIN);
        setContentPane(contenedor);
    }

    public static void abrir() {
        SwingUtilities.invokeLater(() -> {
            Estilo.instalar();
            new VentanaPrincipal().setVisible(true);
        });
    }

    void iniciarSesion(Usuario usuario) {
        quitarSesion();
        sesionActual = PanelFactory.crear(usuario, this);
        contenedor.add(sesionActual, SESION);
        tarjetas.show(contenedor, SESION);
    }

    void cerrarSesion() {
        quitarSesion();
        tarjetas.show(contenedor, LOGIN);
    }

    private void quitarSesion() {
        if (sesionActual != null) {
            contenedor.remove(sesionActual);
            sesionActual = null;
        }
    }
}
