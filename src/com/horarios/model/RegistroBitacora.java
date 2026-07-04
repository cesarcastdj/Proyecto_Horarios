package com.horarios.model;

import java.time.LocalDateTime;

/**
 * Línea de bitácora de auditoría (en memoria hasta conectar DAO/JDBC).
 */
public class RegistroBitacora {

    private int idEvento;

    /** Fecha y hora exacta (LocalDateTime) del sistema en la que ocurrió el suceso. */
    private LocalDateTime fechaHora;

    /** Código identificador primario del usuario involucrado; nulo si fue anónimo o desconocido. */
    private Integer idUsuario;

    /** Nombre de usuario del operador que desencadenó la acción. */
    private String username;

    /** Rol o nivel de privilegios que ostentaba el operador en ese instante. */
    private String rol;

    /** Código alfanumérico que tipifica la acción (ej. "CREATE", "LOGIN_FAIL"). */
    private String accion;

    /** Nombre del subsistema o submódulo donde ocurrió el suceso (ej. "SEGURIDAD"). */
    private String modulo;

    /** Texto explicativo detallado o traza del mensaje de error/éxito producido. */
    private String detalle;

    /** Bandera lógica que estipula si la operación concluyó exitosamente (true) o falló (false). */
    private boolean exito;

    /**
     * Constructor por defecto.
     * Instancia un RegistroBitacora vacío presto a ser poblado en las capas del controlador.
     */
    public RegistroBitacora() {
    }

    public RegistroBitacora(int idEvento, LocalDateTime fechaHora, Integer idUsuario, String username, String rol,
            String accion, String modulo, String detalle, boolean exito) {
        // Fija el identificador único del evento secuencial
        this.idEvento = idEvento;
        // Actualiza el instante cronológico de la bitácora
        this.fechaHora = fechaHora;
        // Configura el ID numérico del operador involucrado
        this.idUsuario = idUsuario;
        // Reemplaza el nombre de usuario del evento actual
        this.username = username;
        // Actualiza el rol del registro en la instancia
        this.rol = rol;
        // Establece el indicador alfanumérico de acción
        this.accion = accion;
        // Actualiza la sección modular afectada en el registro
        this.modulo = modulo;
        // Modifica los detalles textuales de la bitácora
        this.detalle = detalle;
        // Muta el indicador booleano del resultado operativo
        this.exito = exito;
    }

    /**
     * Obtiene la clave secuencial única del evento en la bitácora.
     *
     * @return Entero correlativo de auditoría.
     */
    public int getIdEvento() {
        // Retorna el ID numérico del evento registrado
        return idEvento;
    }

    /**
     * Asigna la clave secuencial identificadora del evento.
     *
     * @param idEvento Nuevo identificador numérico incremental.
     */
    public void setIdEvento(int idEvento) {
        // Fija el identificador único del evento secuencial
        this.idEvento = idEvento;
    }

    /**
     * Obtiene el momento cronológico exacto de la ocurrencia.
     *
     * @return Objeto LocalDateTime con el instante del suceso.
     */
    public LocalDateTime getFechaHora() {
        // Devuelve el objeto temporal de ocurrencia
        return fechaHora;
    }

    /**
     * Define la estampa cronológica en la que se generó la traza.
     *
     * @param fechaHora Instancia temporal representativa.
     */
    public void setFechaHora(LocalDateTime fechaHora) {
        // Actualiza el instante cronológico de la bitácora
        this.fechaHora = fechaHora;
    }

    /**
     * Obtiene el ID del usuario actor del evento.
     *
     * @return Objeto Integer con el ID; puede ser null.
     */
    public Integer getIdUsuario() {
        // Retorna la clave del usuario (puede retornar nulo si es anónimo)
        return idUsuario;
    }

    /**
     * Vincula el identificador numérico del usuario implicado.
     *
     * @param idUsuario ID de la cuenta operadora o null.
     */
    public void setIdUsuario(Integer idUsuario) {
        // Configura el ID numérico del operador involucrado
        this.idUsuario = idUsuario;
    }

    /**
     * Obtiene el identificador textual de la cuenta de usuario.
     *
     * @return Cadena que contiene el nombre de usuario.
     */
    public String getUsername() {
        // Retorna el nombre de cuenta del usuario
        return username;
    }

    /**
     * Configura el nombre textual del usuario en la línea de la bitácora.
     *
     * @param username Nombre alfanumérico del operador.
     */
    public void setUsername(String username) {
        // Reemplaza el nombre de usuario del evento actual
        this.username = username;
    }

    /**
     * Obtiene la etiqueta del rol de privilegios que tenía el usuario.
     *
     * @return Rol del usuario actuante.
     */
    public String getRol() {
        // Devuelve el rol del usuario asignado a la traza
        return rol;
    }

    /**
     * Configura la etiqueta del rol que poseía el operario en el momento de la traza.
     *
     * @param rol Nombre representativo del rol.
     */
    public void setRol(String rol) {
        // Actualiza el rol del registro en la instancia
        this.rol = rol;
    }

    /**
     * Obtiene el tipo de acción que provocó el evento de auditoría.
     *
     * @return Tipo de acción en formato String.
     */
    public String getAccion() {
        // Devuelve el token descriptor de la acción
        return accion;
    }

    /**
     * Configura el tipo de acción ejecutada en el sistema.
     *
     * @param accion Nomenclatura del evento (ej. "UPDATE").
     */
    public void setAccion(String accion) {
        // Establece el indicador alfanumérico de acción
        this.accion = accion;
    }

    /**
     * Obtiene el submódulo o componente donde se originó el registro.
     *
     * @return El nombre del módulo del sistema.
     */
    public String getModulo() {
        // Retorna el módulo origen de la traza
        return modulo;
    }

    /**
     * Configura el submódulo o componente origen de la auditoría.
     *
     * @param modulo Nombre lógico del módulo afectado.
     */
    public void setModulo(String modulo) {
        // Actualiza la sección modular afectada en el registro
        this.modulo = modulo;
    }

    /**
     * Obtiene el desglose o detalle narrativo del suceso acontecido.
     *
     * @return String descriptivo detallado del evento.
     */
    public String getDetalle() {
        // Devuelve la cadena narrativa del suceso
        return detalle;
    }

    /**
     * Configura la traza explícita o descripción detallada del evento.
     *
     * @param detalle Mensaje explicativo o traza técnica de la operación.
     */
    public void setDetalle(String detalle) {
        // Modifica los detalles textuales de la bitácora
        this.detalle = detalle;
    }

    /**
     * Evalúa si la operación concluyó exitosamente o constituyó un fallo de seguridad/negocio.
     *
     * @return true si la operación fue exitosa; false en caso contrario.
     */
    public boolean isExito() {
        // Retorna la bandera lógica de éxito
        return exito;
    }

    /**
     * Define el estado final de éxito de la operación auditada.
     *
     * @param exito true para indicar éxito de la acción, false para fallas o violaciones.
     */
    public void setExito(boolean exito) {
        // Muta el indicador booleano del resultado operativo
        this.exito = exito;
    }
}
