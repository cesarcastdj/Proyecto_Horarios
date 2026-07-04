package com.horarios.view;

import com.horarios.model.Asignatura;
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
 * de los datos de una Asignatura.
 * * @author 
 * @version 1.0
 */
public class AsignaturaFormDialog extends JDialog {

    private final JTextField txtCodigo;
    private final JTextField txtNombre;
    private final JTextField txtHoras;

    // Almacena el objeto resultante de la operación si se confirma el diálogo
    private Asignatura resultado;

    /**
     * Constructor del diálogo de Asignatura.
     *
     * @param owner Ventana principal propietaria del diálogo.
     * @param titulo Título de la ventana del diálogo.
     * @param inicial Objeto Asignatura con datos precargados (para modificación/consulta), o null para nuevo registro.
     * @param soloLectura Si es true, inhabilita la edición de los campos de texto (modo consulta).
     */
    public AsignaturaFormDialog(JFrame owner, String titulo, Asignatura inicial, boolean soloLectura) {
        super(owner, titulo, true);
        setLayout(new BorderLayout(10, 10));

        // Inicialización de campos de texto
        txtCodigo = new JTextField(18);
        txtNombre = new JTextField(18);
        txtHoras = new JTextField(6);

        // Panel central con disposición en cuadrícula (GridBagLayout) para alinear etiquetas y campos
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos de la asignatura"));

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
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtNombre, gbc);

        // Fila 0: Código
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelFormulario.add(new JLabel("Horas semanales (1-20):"), gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtHoras, gbc);

        // Panel inferior para los botones de acción
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");

        // Asignación de eventos a los botones
        btnAceptar.addActionListener(e -> onAceptar(soloLectura));
        btnCancelar.addActionListener(e -> onCancelar());

        panelBotones.add(btnAceptar);
        panelBotones.add(btnCancelar);

        add(panelFormulario, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        // Poblado de campos si se pasó un objeto inicial
        if (inicial != null) {
            txtCodigo.setText(inicial.getCodigo());
            txtNombre.setText(inicial.getNombre());
            txtHoras.setText(String.valueOf(inicial.getHorasSemanales()));
        }

        // Bloqueo de campos si el modo es de solo lectura (Consulta)
        if (soloLectura) {
            txtCodigo.setEditable(false);
            txtNombre.setEditable(false);
            txtHoras.setEditable(false);
        }

        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Valida los datos ingresados y genera el objeto Asignatura resultante si son correctos.
     * Cierra el diálogo al finalizar exitosamente.
     *
     * @param soloLectura Indica si el diálogo está en modo consulta para omitir la validación y solo cerrar.
     */
    private void onAceptar(boolean soloLectura) {
        // Bloqueo de campos si el modo es de solo lectura (Consulta)
        if (soloLectura) {
            resultado = null;
            dispose();
            return;
        }

        // Extracción y limpieza de datos
        String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim() : "";
        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String horasTxt = txtHoras.getText() != null ? txtHoras.getText().trim() : "";

        // Validación de campos vacíos
        if (codigo.isEmpty() || nombre.isEmpty() || horasTxt.isEmpty()) {
            Mensajes.error("Complete todos los campos obligatorios.");
            return;
        }

        // Validación y parseo del campo numérico
        int horas;
        try {
            horas = Integer.parseInt(horasTxt);
        } catch (NumberFormatException ex) {
            Mensajes.error("Ingrese un valor entre 1 y 20 horas semanales.");
            return;
        }
        // Validación de rango lógico para horas
        if (horas < 1 || horas > 20) {
            Mensajes.error("Ingrese un valor entre 1 y 20 horas semanales.");
            return;
        }

        // Construcción del objeto resultante
        Asignatura a = new Asignatura();
        a.setCodigo(codigo);
        a.setNombre(nombre);
        a.setHorasSemanales(horas);
        a.setEstado(1);
        resultado = a;
        dispose();
    }

    /**
     * Cierra el diálogo descartando cualquier cambio ingresado.
     */
    private void onCancelar() {
        resultado = null;
        dispose();
    }

    /**
     * Retorna el objeto capturado por el formulario.
     *
     * @return Objeto Asignatura construido, o null si se canceló la operación.
     */
    public Asignatura getResultado() {
        return resultado;
    }
}

