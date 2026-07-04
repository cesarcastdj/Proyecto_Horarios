package com.horarios.view;

import com.horarios.controller.AsignaturaController;
import com.horarios.model.Asignatura;
import com.horarios.model.Usuario;
import com.horarios.util.CrudPanelUtil;
import com.horarios.util.Mensajes;
import com.horarios.util.PanelPermisosUtil;
import com.horarios.util.PermisosRol;
import com.horarios.util.TablaUtil;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.JFrame;

/**
 * Panel principal para la gestión gráfica (CRUD) del catálogo de Asignaturas.
 * Muestra la tabla con los registros activos y la botonera de acciones.
 * * @author 
 * @version 1.0
 */
public class AsignaturaPanel extends JPanel {

    private final AsignaturaController controller;
    private final Usuario usuarioActual;
    private final AsignaturaTableModel tableModel;
    private final JTable tabla;
    private JScrollPane scrollTabla;

    /**
     * Constructor principal (Sin usuario actual explícito).
     *
     * @param controller Instancia del controlador de asignaturas.
     */
    public AsignaturaPanel(AsignaturaController controller) {
        this(controller, null);
    }

    /**
     * Constructor principal (Sin usuario actual explícito).
     *
     * @param controller Instancia del controlador de asignaturas.
     */
    public AsignaturaPanel(AsignaturaController controller, Usuario usuarioActual) {
        this.controller = controller;
        this.usuarioActual = usuarioActual;
        this.tableModel = new AsignaturaTableModel();
        this.tabla = new JTable(tableModel);
        construirUI();
        refrescarTabla();
    }

    /**
     * Ensambla todos los componentes gráficos, layouts y añade los eventos a los botones.
     */
    private void construirUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Títulos de cabecera
        JLabel lblTitulo = new JLabel("Módulo de Asignaturas", SwingConstants.LEFT);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));

        JLabel lblSubtitulo = new JLabel(
                "Registro y mantenimiento del catálogo de asignaturas.",
                SwingConstants.LEFT);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(lblTitulo, BorderLayout.NORTH);
        header.add(lblSubtitulo, BorderLayout.CENTER);

        // Inicialización de botones de acción
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnConsultar = new JButton("Consultar");
        JButton btnRefrescar = new JButton("Refrescar");
        JButton btnEliminar = new JButton("Eliminar");

        // Enlace de los eventos de clic
        btnRegistrar.addActionListener(e -> registrarAsignaturaDialog());
        btnModificar.addActionListener(e -> modificarAsignaturaDialog());
        btnConsultar.addActionListener(e -> consultarAsignaturaDialog());
        btnRefrescar.addActionListener(e -> refrescarTabla());
        btnEliminar.addActionListener(e -> eliminarAsignatura());

        // Consolidación de barra de acciones y aplicación de restricciones por Rol
        JPanel panelAcciones = CrudPanelUtil.crearBarraAcciones(
                btnRegistrar, btnModificar, btnConsultar, btnRefrescar, btnEliminar);
        PanelPermisosUtil.aplicarBotonesCrud(usuarioActual, PermisosRol.MOD_ASIGNATURAS,
                btnRegistrar, btnModificar, btnEliminar);

        JPanel panelNorte = new JPanel();
        panelNorte.setOpaque(false);
        panelNorte.setLayout(new BoxLayout(panelNorte, BoxLayout.Y_AXIS));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelAcciones.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelNorte.add(header);
        panelNorte.add(panelAcciones);

        // Configuración de la tabla de visualización
        scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Asignaturas registradas (activas)"));
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(22);
        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        add(panelNorte, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
    }

    /**
     * Obtiene la asignatura que el usuario tiene seleccionada actualmente en la JTable.
     *
     * @return El objeto Asignatura seleccionado, o null si no hay selección.
     */
    private Asignatura asignaturaSeleccionada() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getAt(tabla.convertRowIndexToModel(viewRow));
    }

    /**
     * Dispara el flujo para insertar una nueva asignatura abriendo su formulario modal.
     */
    private void registrarAsignaturaDialog() {
        JFrame owner = (JFrame) javax.swing.SwingUtilities.getWindowAncestor(this);
        AsignaturaFormDialog dlg = new AsignaturaFormDialog(owner, "Registrar Asignatura", null, false);
        dlg.setVisible(true);
        Asignatura a = dlg.getResultado();
        if (a == null) {
            return;
        }
        // Petición al controlador para registrar en base de datos
        Asignatura creada = controller.registrar(a);
        if (creada == null) {
            String err = controller.getUltimoError();
            Mensajes.error(err != null ? err : "Ya existe una asignatura registrada con el mismo código.");
            return;
        }
        Mensajes.info("Asignatura registrada correctamente.\n\nCódigo: " + creada.getCodigo());
        refrescarTabla();
    }

    /**
     * Dispara el flujo de modificación tomando la fila seleccionada o pidiendo el código.
     */
    private void modificarAsignaturaDialog() {
        Asignatura existente = asignaturaSeleccionada();
        // Si no hay fila seleccionada, se pide ingreso manual del identificador
        if (existente == null) {
            String codigo = Mensajes.pedirTextoNoVacioCancelable("Seleccione una fila o ingrese el CÓDIGO de la asignatura a modificar:");
            if (codigo == null) {
                return;
            }
            existente = controller.buscarPorCodigo(codigo);
            if (existente == null || existente.getEstado() != 1) {
                Mensajes.error("No se encontró una asignatura activa con el código indicado.");
                return;
            }
        }

        JFrame owner = (JFrame) javax.swing.SwingUtilities.getWindowAncestor(this);
        AsignaturaFormDialog dlg = new AsignaturaFormDialog(owner, "Modificar Asignatura", existente, false);
        dlg.setVisible(true);
        Asignatura actualizado = dlg.getResultado();
        if (actualizado == null) {
            return;
        }
        // Re-asignación del ID primario para asegurar el UPDATE correcto
        actualizado.setIdAsignatura(existente.getIdAsignatura());
        boolean ok = controller.actualizar(actualizado);
        if (ok) {
            Mensajes.info("Asignatura actualizada correctamente.");
            refrescarTabla();
        } else {
            String err = controller.getUltimoError();
            Mensajes.error(err != null ? err : "No se pudo modificar la asignatura.\n\nVerifique que el código no esté duplicado.");
        }
    }

    /**
     * Dispara el flujo de consulta, mostrando el formulario modal en modo de solo lectura.
     */
    private void consultarAsignaturaDialog() {
        Asignatura a = asignaturaSeleccionada();
        if (a == null) {
            String codigo = Mensajes.pedirTextoNoVacioCancelable("Seleccione una fila o ingrese el CÓDIGO de la asignatura a consultar:");
            if (codigo == null) {
                return;
            }
            a = controller.buscarPorCodigo(codigo);
            if (a == null || a.getEstado() != 1) {
                Mensajes.error("No se encontró una asignatura activa con el código indicado.");
                return;
            }
        }
        JFrame owner = (JFrame) javax.swing.SwingUtilities.getWindowAncestor(this);
        // Llamada con el parámetro soloLectura = true
        AsignaturaFormDialog dlg = new AsignaturaFormDialog(owner, "Consultar Asignatura", a, true);
        dlg.setVisible(true);
    }

    /**
     * Dispara el flujo de eliminación lógica del registro (cambio de estado).
     */
    private void eliminarAsignatura() {
        Asignatura existente = asignaturaSeleccionada();
        // Si no hay fila seleccionada, se pide ingreso manual del identificador
        if (existente == null) {
            String codigo = Mensajes.pedirTextoNoVacioCancelable("Seleccione una fila o ingrese el CÓDIGO de la asignatura a eliminar:");
            if (codigo == null) {
                return;
            }
            existente = controller.buscarPorCodigo(codigo);
            if (existente == null || existente.getEstado() != 1) {
                Mensajes.error("No se encontró una asignatura activa con el código indicado.");
                return;
            }
        }
        // Confirmación de seguridad antes de borrar
        int opcion = Mensajes.confirmar("¿Está seguro de eliminar esta asignatura?\n\nCódigo: " + existente.getCodigo()
                + "\nNombre: " + existente.getNombre());
        if (opcion == 0) {
            boolean ok = controller.eliminarLogico(existente.getIdAsignatura());
            if (ok) {
                Mensajes.info("Asignatura eliminada.");
                refrescarTabla();
            } else {
                Mensajes.error("No se pudo eliminar la asignatura.");
            }
        }
    }

    /**
     * Fuerza a la tabla a recargar los datos actualizados desde la base de datos
     * y reajusta la anchura de las columnas.
     */
    private void refrescarTabla() {
        tableModel.setDatos(controller.listarActivas());
        // Ajuste inteligente del tamaño de las columnas basado en su contenido
        TablaUtil.aplicarAnchosContenidoYRellenarPadre(scrollTabla, tabla, 14, 52, 520, new int[]{1});
    }

    /**
     * Método público expuesto para permitir el refresco desde componentes externos.
     */
    public void refrescar() {
        refrescarTabla();
    }

    /**
     * Clase interna que actúa como modelo de datos personalizado para renderizar
     * las Asignaturas en el componente JTable.
     */
    private class AsignaturaTableModel extends AbstractTableModel {

        private final String[] columnas = new String[]{"Código", "Nombre", "Horas"};
        private List<Asignatura> datos;

        public AsignaturaTableModel() {
            this.datos = new java.util.ArrayList<>();
        }

        /**
         * Actualiza el listado subyacente y notifica a la UI del cambio.
         */
        public void setDatos(List<Asignatura> datos) {
            this.datos = datos != null ? datos : new java.util.ArrayList<>();
            fireTableDataChanged();
        }

        /**
         * Recupera el objeto original dada una fila de la tabla.
         */
        public Asignatura getAt(int row) {
            if (row < 0 || row >= datos.size()) {
                return null;
            }
            return datos.get(row);
        }

        @Override
        public int getRowCount() {
            return datos.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnas[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Asignatura a = datos.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return a.getCodigo();
                case 1:
                    return a.getNombre();
                case 2:
                    return a.getHorasSemanales();
                default:
                    return "";
            }
        }
    }
}
