package com.mycompany.sistemahospitalario.ui.grafica;

import com.mycompany.sistemahospitalario.modelo.EstadoCita;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Colores, fuentes y mensajes compartidos por todas las pantallas. */
final class Estilo {

    static final Color AZUL = new Color(0x1F5FA8);
    static final Color FONDO = new Color(0xF4F7FB);
    static final Color ROJO = new Color(0xB3261E);
    static final Color VERDE = new Color(0x1B7F3B);
    static final Color AMBAR = new Color(0xD9922E);

    /** Colores de los graficos (distinguibles entre si). */
    static final java.util.List<Color> PALETA = java.util.List.of(
            new Color(0x1F5FA8), new Color(0xD9922E), new Color(0x1B7F3B),
            new Color(0x8E44AD), new Color(0xC0392B), new Color(0x16A0A0));

    private Estilo() {
    }

    static void instalar() {
        UIManager.put("OptionPane.yesButtonText", "Si");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Si no se puede, Swing usa su aspecto por defecto.
        }
    }

    static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, 20f));
        return etiqueta;
    }

    /** Etiqueta roja para mensajes de error junto a un campo. */
    static JLabel etiquetaError() {
        JLabel etiqueta = new JLabel(" ");
        etiqueta.setForeground(ROJO);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.PLAIN, 12f));
        return etiqueta;
    }

    static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, html(mensaje),
                "Corrija la informacion", JOptionPane.ERROR_MESSAGE);
    }

    static void mostrarInfo(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, html(mensaje),
                "Sistema Hospitalario", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String html(String mensaje) {
        return "<html><body style='width:320px'>" + mensaje + "</body></html>";
    }

    static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    static JTable tabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(false);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new RenderizadorEstado());
        return tabla;
    }

    /** Pinta la columna "Estado" con un color segun el estado de la cita. */
    private static final class RenderizadorEstado extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                boolean seleccionada, boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            setHorizontalAlignment(SwingConstants.LEFT);

            boolean esEstado = "Estado".equals(tabla.getColumnName(columna));
            if (esEstado && !seleccionada && valor != null) {
                String texto = valor.toString();
                if (texto.equals(EstadoCita.ATENDIDA.getEtiqueta())) {
                    setForeground(VERDE);
                } else if (texto.equals(EstadoCita.PROGRAMADA.getEtiqueta())) {
                    setForeground(AZUL);
                } else {
                    setForeground(new Color(0x9A6700));
                }
                setFont(getFont().deriveFont(Font.BOLD));
            } else if (!seleccionada) {
                setForeground(tabla.getForeground());
            }
            return this;
        }
    }
}
