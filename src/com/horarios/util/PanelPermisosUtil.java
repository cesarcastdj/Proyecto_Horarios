package com.horarios.util;

import com.horarios.model.Usuario;
import javax.swing.JButton;

/**
 * Clase utilitaria final encargada de gestionar y aplicar las políticas de seguridad visual.
 * Modifica dinámicamente los estados operativos de los botones CRUD según el rol del usuario en sesión.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public final class PanelPermisosUtil {

    /**
     * Constructor privado para imposibilitar la instanciación de un componente puramente utilitario.
     */
    private PanelPermisosUtil() {
    }

    public static void aplicarBotonesCrud(Usuario usuario, String modulo,
            JButton btnRegistrar, JButton btnModificar, JButton btnEliminar) {
        boolean editar = PermisosRol.puedeEditarModulo(usuario, modulo);
        if (btnRegistrar != null) {
            btnRegistrar.setEnabled(editar);
        }
        if (btnModificar != null) {
            btnModificar.setEnabled(editar);
        }
        if (btnEliminar != null) {
            btnEliminar.setEnabled(editar);
        }
    }
}
