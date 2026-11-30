package com.mycompany.sistemahospitalario.ui.grafica;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/** Grafico de barras dibujado con Java2D (sin librerias externas). */
final class GraficoBarras extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String titulo;
    private final List<Color> colores;
    private Map<String, Long> datos = new LinkedHashMap<>();

    GraficoBarras(String titulo, List<Color> colores) {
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

        int ancho = getWidth();
        int alto = getHeight();

        g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
        g2.setColor(new Color(0x222222));
        g2.drawString(titulo, 14, 22);

        if (datos.isEmpty() || datos.values().stream().allMatch(v -> v == 0)) {
            g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            g2.setColor(Color.GRAY);
            g2.drawString("Sin datos para mostrar", 14, alto / 2);
            g2.dispose();
            return;
        }

        int izquierda = 38;
        int derecha = 14;
        int arriba = 40;
        int abajo = 34;
        int areaAncho = ancho - izquierda - derecha;
        int areaAlto = alto - arriba - abajo;

        long maximo = datos.values().stream().mapToLong(Long::longValue).max().orElse(1);
        long paso = Math.max(1, (long) Math.ceil(maximo / 5.0));
        long tope = ((maximo + paso - 1) / paso) * paso;

        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics fm = g2.getFontMetrics();

        // Lineas guia y valores del eje vertical (siempre enteros: son conteos).
        for (long v = 0; v <= tope; v += paso) {
            int y = arriba + areaAlto - (int) (areaAlto * v / (double) tope);
            g2.setColor(new Color(0xE3E8EF));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(izquierda, y, izquierda + areaAncho, y);
            g2.setColor(Color.DARK_GRAY);
            String texto = String.valueOf(v);
            g2.drawString(texto, izquierda - 6 - fm.stringWidth(texto), y + fm.getAscent() / 2 - 1);
        }

        int n = datos.size();
        int hueco = areaAncho / n;
        int anchoBarra = Math.min(60, (int) (hueco * 0.6));
        int i = 0;

        for (Map.Entry<String, Long> e : datos.entrySet()) {
            int altoBarra = (int) (areaAlto * e.getValue() / (double) tope);
            int x = izquierda + i * hueco + (hueco - anchoBarra) / 2;
            int y = arriba + areaAlto - altoBarra;

            g2.setColor(colores.get(i % colores.size()));
            g2.fillRoundRect(x, y, anchoBarra, Math.max(altoBarra, 0), 6, 6);

            g2.setColor(new Color(0x222222));
            String valor = String.valueOf(e.getValue());
            g2.drawString(valor, x + (anchoBarra - fm.stringWidth(valor)) / 2, y - 4);

            String etiqueta = recortar(e.getKey(), fm, hueco - 4);
            g2.drawString(etiqueta, izquierda + i * hueco + (hueco - fm.stringWidth(etiqueta)) / 2,
                    arriba + areaAlto + 16);
            i++;
        }

        g2.setColor(Color.GRAY);
        g2.drawLine(izquierda, arriba + areaAlto, izquierda + areaAncho, arriba + areaAlto);
        g2.dispose();
    }

    private static String recortar(String texto, FontMetrics fm, int anchoMaximo) {
        if (fm.stringWidth(texto) <= anchoMaximo) {
            return texto;
        }
        String corto = texto;
        while (corto.length() > 1 && fm.stringWidth(corto + "...") > anchoMaximo) {
            corto = corto.substring(0, corto.length() - 1);
        }
        return corto + "...";
    }
}
