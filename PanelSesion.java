package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.servicio.GestorHospitalario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Pantalla base de un usuario con sesion iniciada (Template Method: la barra
 * superior y "Cerrar sesion" son fijas; cada rol pone su contenido).
 */
abstract class PanelSesion extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final GestorHospitalario gestor = GestorHospitalario.getInstancia();
    protected final VentanaPrincipal ventana;

    protected PanelSesion(VentanaPrincipal ventana, String titulo, String subtitulo) {
        this.ventana = ventana;
        setLayout(new BorderLayout());

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.AZUL);
        barra.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setForeground(Color.WHITE);
        etiquetaTitulo.setFont(etiquetaTitulo.getFont().deriveFont(Font.BOLD, 18f));

        JLabel etiquetaSubtitulo = new JLabel(subtitulo);
        etiquetaSubtitulo.setForeground(new Color(0xD6E4F5));

        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(etiquetaTitulo, BorderLayout.NORTH);
        textos.add(etiquetaSubtitulo, BorderLayout.SOUTH);

        JButton cerrar = new JButton("Cerrar sesion");
        cerrar.addActionListener(e -> ventana.cerrarSesion());

        barra.add(textos, BorderLayout.WEST);
        barra.add(cerrar, BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);
    }

    protected void setContenido(Component contenido) {
        add(contenido, BorderLayout.CENTER);
    }
}
