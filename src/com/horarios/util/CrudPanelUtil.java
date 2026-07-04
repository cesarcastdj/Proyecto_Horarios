package com.horarios.util;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Barra de acciones CRUD en dos filas para que «Eliminar» siempre sea visible. */
public final class CrudPanelUtil {

    /**
     * Constructor privado para prevenir instancias innecesarias de una clase puramente estática.
     */
    private CrudPanelUtil() {
    }

    public static JPanel crearBarraAcciones(
            JButton btnRegistrar,
            JButton btnModificar,
            JButton btnConsultar,
            JButton btnRefrescar,
            JButton btnEliminar) {
        Dimension size = new Dimension(150, 34);
        // Homogeniza las dimensiones de la botonera principal
        aplicarTamano(btnRegistrar, size);
        aplicarTamano(btnModificar, size);
        aplicarTamano(btnConsultar, size);
        aplicarTamano(btnRefrescar, size);
        // Configuración explícita para destacar el botón de eliminación lógica
        btnEliminar.setPreferredSize(new Dimension(150, 34));
        btnEliminar.setText("Eliminar");
        btnEliminar.setFont(new Font("SansSerif", Font.BOLD, 12));

        // Inicialización de la primera línea de componentes visuales
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fila1.setOpaque(false);
        fila1.add(btnRegistrar);
        fila1.add(btnModificar);
        fila1.add(btnConsultar);

        // Inicialización de la segunda línea para optimizar el espacio vertical
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fila2.setOpaque(false);
        fila2.add(btnRefrescar);
        fila2.add(btnEliminar);

        // Envoltura principal de disposición vertical mediante BoxLayout
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        // Alineación estricta a la izquierda para mantener la simetría gráfica
        fila1.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        fila2.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        panel.add(fila1);
        panel.add(fila2);
        return panel;
    }

    /**
     * Configura de forma unificada las dimensiones físicas de un componente de control.
     *
     * @param b El botón Swing a redimensionar.
     * @param d El objeto Dimension que contiene los límites espaciales.
     */
    private static void aplicarTamano(JButton btn, Dimension size) {
        if (btn != null) {
            btn.setPreferredSize(size);
        }
    }
}
