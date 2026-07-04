package com.horarios.controller;

import com.horarios.model.RegistroBitacora;
import com.horarios.model.Usuario;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bitácora de auditoría en memoria. En la fase JDBC delegará en DAO; la vista no usa SQL.
 */
public class BitacoraController {

    /** Evita crecimiento ilimitado en sesiones largas de demostración. */
    private static final int MAX_REGISTROS_EN_MEMORIA = 5000;

    /**
     * Constructor por defecto del controlador. Inicializa el indicador de estado 
     * de la base de datos y configura la instancia del objeto de acceso a datos (DAO).
     */
    public BitacoraController() {
        this.jdbc = com.horarios.util.PersistenciaConfig.isJdbcDisponible();
        this.bitacoraDAO = jdbc ? new com.horarios.model.dao.BitacoraDAO() : null;
    }

    /** Constante que identifica la acción de un inicio de sesión exitoso. */
    public static final String ACCION_LOGIN_OK = "LOGIN_OK";

    /** Constante que identifica la acción de un intento fallido de inicio de sesión. */
    public static final String ACCION_LOGIN_FAIL = "LOGIN_FAIL";

    /** Constante que identifica la acción de cierre de sesión de un usuario. */
    public static final String ACCION_LOGOUT = "LOGOUT";

    /** Constante que identifica la acción de creación de un registro (CRUD). */
    public static final String ACCION_CREATE = "CREATE";

    /** Constante que identifica la acción de modificación de un registro (CRUD). */
    public static final String ACCION_UPDATE = "UPDATE";

    /** Constante que identifica la acción de eliminación lógica de un registro (CRUD). */
    public static final String ACCION_DELETE_LOGIC = "DELETE_LOGIC";

    /** Constante que identifica la acción de exportación de datos en el sistema. */
    public static final String ACCION_EXPORT = "EXPORT";

    /** Constante que define la etiqueta del módulo de auditoría de seguridad. */
    public static final String MODULO_SEGURIDAD = "SEGURIDAD";

    private final List<RegistroBitacora> registros = new ArrayList<>();

    /** Secuenciador numérico incremental para otorgar identificadores únicos a los registros en memoria. */
    private int siguienteId = 1;

    /** Objeto de acceso a datos asignado para la persistencia de auditoría en la base de datos. */
    private final com.horarios.model.dao.BitacoraDAO bitacoraDAO;

    /** Bandera que determina si se cuenta con acceso operativo a los servicios JDBC. */
    private final boolean jdbc;

    /**
     * Registra un evento (fecha/hora = ahora). Los más recientes quedan primero en {@link #listarOrdenFechaDesc()}.
     */
    public synchronized void registrar(Integer idUsuario, String username, String rol, String accion, String modulo,
            String detalle, boolean exito) {
        // Garantiza que las cadenas de texto ingresadas no generen valores nulos no controlados
        String u = username != null ? username : "";
        String r = rol != null ? rol : "";
        String d = detalle != null ? detalle : "";
        // Instanciación del nuevo registro de bitácora con los datos procesados y la fecha actual
        RegistroBitacora reg = new RegistroBitacora(siguienteId++, LocalDateTime.now(), idUsuario, u, r, accion, modulo, d, exito);
        // Inserta el nuevo registro al inicio de la lista para agilizar las lecturas descendentes
        registros.add(0, reg);
        // Remueve de forma cíclica el último elemento de la lista si supera la cuota permitida
        while (registros.size() > MAX_REGISTROS_EN_MEMORIA) {
            registros.remove(registros.size() - 1);
        }
        // Evaluación y ejecución de la persistencia física en el motor relacional SQL
        if (jdbc && bitacoraDAO != null) {
            try {
                bitacoraDAO.insertar(reg);
            } catch (java.sql.SQLException ex) {
                // Mantiene copia en memoria aunque falle JDBC
            }
        }
    }

    /**
     * Registra un evento estandarizado de inicio de sesión exitoso en la bitácora.
     *
     * @param u El objeto Usuario que ha logrado autenticarse.
     */
    public void registrarLoginExitoso(Usuario u) {
        // Validación preventiva contra objetos nulos entrantes
        if (u == null) {
            return;
        }
        registrar(u.getIdUsuario(), u.getUsername(), u.getRol(), ACCION_LOGIN_OK, MODULO_SEGURIDAD,
                "Inicio de sesión correcto.", true);
    }

    /**
     * Registra un evento estandarizado de intento fallido de inicio de sesión en la bitácora.
     * Extrae de forma segura los atributos de identidad si el usuario fue localizado previamente.
     *
     * @param usernameIntento    El nombre de usuario o credencial ingresada en la tentativa.
     * @param detalle            Causa, motivo o descripción extendida del fallo de autenticación.
     * @param usuarioEncontrado El objeto Usuario coincidente encontrado, o null si no existe.
     */
    public void registrarLoginFallido(String usernameIntento, String detalle, Usuario usuarioEncontrado) {
        // Define el identificador y el rol evaluando la existencia previa del registro del usuario
        Integer id = usuarioEncontrado != null ? usuarioEncontrado.getIdUsuario() : null;
        String rol = usuarioEncontrado != null && usuarioEncontrado.getRol() != null ? usuarioEncontrado.getRol() : "";
        registrar(id, usernameIntento, rol, ACCION_LOGIN_FAIL, MODULO_SEGURIDAD, detalle, false);
    }

    /**
     * Registra un evento estandarizado de cierre de sesión en la bitácora de auditoría.
     * Contempla escenarios donde los datos del usuario son desconocidos o nulos.
     *
     * @param u El objeto Usuario que finaliza su sesión activa; puede ser null.
     */
    public void registrarLogout(Usuario u) {
        // Validación preventiva contra objetos nulos entrantes
        if (u == null) {
            registrar(null, "(desconocido)", "", ACCION_LOGOUT, MODULO_SEGURIDAD, "Cierre de sesión.", true);
            return;
        }
        registrar(u.getIdUsuario(), u.getUsername(), u.getRol(), ACCION_LOGOUT, MODULO_SEGURIDAD,
                "Cierre de sesión.", true);
    }

    /**
     * Recupera el listado de todos los eventos registrados ordenados cronológicamente 
     * de manera descendente. Prioriza la consulta desde la base de datos si la conexión 
     * JDBC se encuentra disponible; de lo contrario, retorna la colección local en memoria.
     *
     * @return Una vista inmutable (List) que contiene las instancias de RegistroBitacora.
     */
    public synchronized List<RegistroBitacora> listarOrdenFechaDesc() {
        // Evaluación y ejecución de la persistencia física en el motor relacional SQL
        if (jdbc && bitacoraDAO != null) {
            try {
                List<RegistroBitacora> bd = bitacoraDAO.listarOrdenFechaDesc();
                if (!bd.isEmpty()) {
                    // Envuelve la lista para garantizar su protección frente a escrituras externas
                    return Collections.unmodifiableList(bd);
                }
            } catch (java.sql.SQLException ex) {
                // fallback memoria
            }
        }
        // Devuelve una réplica inmutable protegida estructurada desde la lista local en memoria
        return Collections.unmodifiableList(new ArrayList<>(registros));
    }
}
