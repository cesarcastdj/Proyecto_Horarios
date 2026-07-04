package com.horarios.view;

import com.horarios.model.Aula;
import com.horarios.util.Mensajes;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Cuadro de diálogo modal para el formulario de captura, edición o visualización
 * de los datos de un Aula física.
 * * @author 
 * @version 1.0
 */
public class AulaFormDialog extends JDialog {

    private final JTextField txtCodigo;
    private final JTextField txtDescripcion;
    private final JTextField txtCapacidad;

    // Almacena el objeto resultante una vez que el usuario confirma el diálogo
    private Aula resultado;

    /**
     * Constructor del diálogo de Aula.
     *
     * @param owner Ventana principal que convoca a este diálogo.
     * @param titulo Título de ventana.
     * @param inicial Objeto Aula con datos para llenar los campos (edición/lectura) o null si es nuevo.
     * @param soloLectura Si es true, impide la modificación de los campos de texto.
     */
    public AulaFormDialog(JFrame owner, String titulo, Aula inicial, boolean soloLectura) {
        super(owner, titulo, true);
        setLayout(new BorderLayout(10, 10));

        // Inicialización de cajas de texto
        txtCodigo = new JTextField(18);
        txtDescripcion = new JTextField(18);
        txtCapacidad = new JTextField(6);

        // Panel de captura de datos centrado
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del aula"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 0: Código
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtCodigo, gbc);

        // Fila 0: Código
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelFormulario.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtDescripcion, gbc);

        // Fila 0: Código
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelFormulario.add(new JLabel("Capacidad (1-200):"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtCapacidad, gbc);

        // Panel de confirmación inferior
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");

        btnAceptar.addActionListener(e -> onAceptar(soloLectura));
        btnCancelar.addActionListener(e -> onCancelar());

        panelBotones.add(btnAceptar);
        panelBotones.add(btnCancelar);

        add(panelFormulario, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        // Llenado en caso de existir datos previos
        if (inicial != null) {
            txtCodigo.setText(inicial.getCodigo());
            txtDescripcion.setText(inicial.getDescripcion());
            txtCapacidad.setText(String.valueOf(inicial.getCapacidad()));
        }

        // Bloqueo de los inputs
        if (soloLectura) {
            txtCodigo.setEditable(false);
            txtDescripcion.setEditable(false);
            txtCapacidad.setEditable(false);
        }

        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Valida y recupera los datos de la UI al presionar Aceptar.
     *
     * @param soloLectura Indica si solo se debe cerrar el diálogo.
     */
    private void onAceptar(boolean soloLectura) {
        // Bloqueo de los inputs
        if (soloLectura) {
            resultado = null;
            dispose();
            return;
        }

        String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim() : "";
        String descripcion = txtDescripcion.getText() != null ? txtDescripcion.getText().trim() : "";
        String capTxt = txtCapacidad.getText() != null ? txtCapacidad.getText().trim() : "";

        // Control de campos obligatorios
        if (codigo.isEmpty() || descripcion.isEmpty() || capTxt.isEmpty()) {
            Mensajes.error("Complete todos los campos obligatorios.");
            return;
        }

        // Control numérico para la capacidad
        int capacidad;
        try {
            capacidad = Integer.parseInt(capTxt);
        } catch (NumberFormatException ex) {
            Mensajes.error("Ingrese una capacidad entre 1 y 200 personas.");
            return;
        }
        // Verificación de capacidad mínima y máxima operativa
        if (capacidad < 1 || capacidad > 200) {
            Mensajes.error("Ingrese una capacidad entre 1 y 200 personas.");
            return;
        }

        // Ensambla el objeto resultante
        Aula a = new Aula();
        a.setCodigo(codigo);
        a.setDescripcion(descripcion);
        a.setCapacidad(capacidad);
        a.setEstado(1);
        resultado = a;
        dispose();
    }

    /**
     * Aborta el registro o edición, asignando un null al resultado.
     */
    private void onCancelar() {
        resultado = null;
        dispose();
    }

    /**
     * @return El objeto Aula poblado o null si se canceló.
     */
    public Aula getResultado() {
        return resultado;
    }
}

