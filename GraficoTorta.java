package com.mycompany.sistemahospitalario.ui.grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/** Grafico circular (torta) con leyenda, dibujado con Java2D. */
final class GraficoTorta extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String titulo;
    private final List<Color> colores;
    private Map<String, Long> datos = new LinkedHashMap<>();

    GraficoTorta(String titulo, List<Color> colores) {
        this.titulo = titulo;
        this.colores = colores;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(380, 260));
    }

    void actualizar(Map<String, Long> nuevosDatos) {
        this.datos = new LinkedHashMap<>(nuevosDatos);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
        g2.setColor(new Color(0x222222));
        g2.drawString(titulo, 14, 22);

        long total = datos.values().stream().mapToLong(Long::longValue).sum();

        if (total == 0) {
            g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            g2.setColor(Color.GRAY);
            g2.drawString("Sin datos para mostrar", 14, getHeight() / 2);
            g2.dispose();
            return;
        }

        int diametro = Math.min(getHeight() - 70, (int) (getWidth() * 0.5));
        diametro = Math.max(diametro, 60);
        int x = 20;
        int y = 40 + Math.max(0, (getHeight() - 50 - diametro) / 2);

        double inicio = 90;
        int i = 0;
        for (Map.Entry<String, Long> e : datos.entrySet()) {
            if (e.getValue() > 0) {
                double angulo = -360.0 * e.getValue() / total;
                g2.setColor(colores.get(i % colores.size()));
                g2.fill(new Arc2D.Double(x, y, diametro, diametro, inicio, angulo, Arc2D.PIE));
                g2.setColor(Color.WHITE);
                g2.draw(new Arc2D.Double(x, y, diametro, diametro, inicio, angulo, Arc2D.PIE));
                inicio += angulo;
            }
            i++;
        }

        // Leyenda a la derecha: color, nombre, cantidad y porcentaje.
        g2.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        FontMetrics fm = g2.getFontMetrics();
        int lx = x + diametro + 24;
        int ly = y + 10;
        i = 0;
        for (Map.Entry<String, Long> e : datos.entrySet()) {
            g2.setColor(colores.get(i % colores.size()));
            g2.fillRoundRect(lx, ly - 10, 12, 12, 3, 3);
            g2.setColor(new Color(0x222222));
            String texto = e.getKey() + ": " + e.getValue()
                    + String.format(" (%.0f%%)", 100.0 * e.getValue() / total);
            int disponible = getWidth() - (lx + 18) - 6;
            while (texto.length() > 4 && fm.stringWidth(texto) > disponible) {
                texto = texto.substring(0, texto.length() - 1);
            }
            g2.drawString(texto, lx + 18, ly);
            ly += 20;
            i++;
        }
        g2.dispose();
    }
}
