package com.horarios.util;

import com.horarios.controller.BitacoraController;
import com.horarios.model.Usuario;

/**
 * Contexto compartido: mensajes de validación y auditoría en memoria.
 */
public abstract class ControladorBase {

    /** Almacena la descripción textual de la última violación de regla de negocio o excepción capturada. */
    protected String ultimoError;

    /** Instancia del controlador de bitácora encargado del registro permanente de eventos. */
    protected BitacoraController bitacora;

    /** Modelo del usuario que mantiene la sesión activa en el hilo de ejecución actual. */
    protected Usuario usuarioSesion;

    /**
     * Obtiene el mensaje del último error registrado en el controlador.
     *
     * @return Cadena con la descripción del error; null si no hay incidencias.
     */
    public String getUltimoError() {
        return ultimoError;
    }

    /**
     * Asigna un nuevo mensaje descriptivo detallando la falla de una operación.
     *
     * @param mensaje Descripción del problema ocurrido.
     */
    protected void setUltimoError(String mensaje) {
        this.ultimoError = mensaje;
    }

    /**
     * Limpia el estado de error restableciendo el puntero a nulo.
     */
    protected void limpiarError() {
        this.ultimoError = null;
    }

    /**
     * Inyecta las dependencias necesarias de seguridad y auditoría en memoria.
     * Vincula el flujo operativo actual con el usuario firmante.
     *
     * @param bitacora El controlador activo de logs del sistema.
     * @param usuarioSesion El usuario autenticado en la interfaz.
     */
    public void setContextoAuditoria(BitacoraController bitacora, Usuario usuarioSesion) {
        this.bitacora = bitacora;
        this.usuarioSesion = usuarioSesion;
    }

    /**
     * Helper encargado de estructurar y despachar un evento de persistencia hacia la bitácora.
     * Evalúa de forma preventiva la existencia del componente antes de invocar el registro.
     *
     * @param modulo El nombre del módulo donde se origina la acción (ej. "DOCENTES").
     * @param accion El tipo de transacción efectuada (ej. "INSERTAR", "ELIMINAR").
     * @param detalle Descripción personalizada sobre las entidades afectadas.
     * @param exito Status lógico del resultado de la transacción.
     */
    protected void auditarCrud(String modulo, String accion, String detalle, boolean exito) {
        if (bitacora == null) {
            return;
        }
        // Extrae las credenciales del usuario actual protegiendo el flujo ante referencias nulas
        Integer id = usuarioSesion != null ? usuarioSesion.getIdUsuario() : null;
        String user = usuarioSesion != null ? usuarioSesion.getUsername() : "";
        String rol = usuarioSesion != null && usuarioSesion.getRol() != null ? usuarioSesion.getRol() : "";
        // Despacha la persistencia del log de auditoría
        bitacora.registrar(id, user, rol, accion, modulo, detalle, exito);
    }
}
