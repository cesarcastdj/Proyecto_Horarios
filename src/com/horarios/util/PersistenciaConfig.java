package com.horarios.util;

import java.sql.Connection;

/**
 * Activa JDBC cuando XAMPP/MySQL responde; si no, el sistema usa listas en memoria.
 */
public final class PersistenciaConfig {

    /** Debe ser true: la aplicación requiere MySQL para iniciar. */
    public static final boolean INTENTAR_JDBC = true;

    /** Caché lógica interna que preserva el estado de accesibilidad del motor de base de datos. */
    private static Boolean jdbcDisponible;

    /**
     * Constructor privado para prevenir la instanciación de este componente de configuración global.
     */
    private PersistenciaConfig() {
    }

    /**
     * Consulta el estado actual de viabilidad de la persistencia JDBC relacional.
     * Utiliza un mecanismo de inicialización perezosa (Lazy Initialization) evaluando la conexión 
     * únicamente la primera vez y retornando el estado en caché en subsecuentes llamadas.
     *
     * @return true si el driver responde y la base de datos acepta peticiones; false si se fuerza el modo aislado.
     */
    public static boolean isJdbcDisponible() {
        if (!INTENTAR_JDBC) {
            return false;
        }
        if (jdbcDisponible == null) {
            jdbcDisponible = probarConexion();
        }
        return jdbcDisponible;
    }

    /**
     * Realiza un diagnóstico de sondeo en tiempo real invocando el canal silencioso de conexión.
     *
     * @return true si se logra consolidar un canal {@link Connection} válido y abierto; false ante fallos físicos de red o MySQL.
     */
    public static boolean probarConexion() {
        Connection c = Conexion.getInstancia().getConexionSilenciosa();
        return c != null;
    }

    /**
     * Invalida los estados cacheados de disponibilidad, forzando al sistema a reevaluar 
     * el estado del servicio en la siguiente interacción de persistencia.
     */
    public static void reiniciarCache() {
        jdbcDisponible = null;
    }
}
