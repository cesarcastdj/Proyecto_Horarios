package com.horarios.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestor centralizado de conexiones bajo el patrón de diseño Singleton.
 * Proporciona el canal de comunicación JDBC con el servidor de bases de datos MySQL.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class Conexion {

    /** Instancia única de la clase compartida globalmente (Singleton). */
    private static Conexion instancia;

    /** Objeto Connection activo que encapsula la sesión con el motor de base de datos. */
    private Connection conexion;

    /** Dirección URL de conectividad JDBC del servidor MySQL local. */
    private final String url;

    /** Nombre del usuario administrador de la base de datos. */
    private final String usuario;

    /** Clave secreta correspondiente al usuario de acceso de la base de datos. */
    private final String clave;

    /**
     * Constructor privado que inicializa los parámetros predeterminados de conexión.
     * Restringe la instanciación externa para mantener el ciclo único del Singleton.
     */
    private Conexion() {
        this.url = "jdbc:mysql://localhost:3306/db_horarios_unefa?useSSL=false&serverTimezone=UTC";
        this.usuario = "root";
        this.clave = "";
    }

    /**
     * Recupera o inicializa la instancia única del administrador de conexiones.
     * Guaranteed thread-safe entry point para los componentes DAO.
     *
     * @return El objeto único Conexion activo en el sistema.
     */
    public static Conexion getInstancia() {
        if (instancia == null) {
            instancia = new Conexion();
        }
        return instancia;
    }

    /** Prueba de conexión al arrancar (sin diálogos si falla el driver o MySQL). */
    public Connection getConexionSilenciosa() {
        return obtenerConexion(false);
    }

    /** Conexión para operaciones JDBC; muestra error si no hay driver o BD. */
    public Connection getConexion() {
        return obtenerConexion(true);
    }

    /**
     * Método interno de abstracción encargado de instanciar y validar el Driver físico.
     * Controla las excepciones críticas de infraestructura relacional.
     * * @param mostrarDialogo Boolean que determina si se renderizan alertas visuales ante errores.
     * @return Conexión instanciada o null en caso de falla de hardware/configuración.
     */
    private Connection obtenerConexion(boolean mostrarDialogo) {
        try {
            // Verifica si el canal actual es nulo o si ha sido cerrado previamente por tiempo de espera
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(url, usuario, clave);
            }
        } catch (ClassNotFoundException ex) {
            conexion = null;
            if (mostrarDialogo) {
                Mensajes.error("No se encontró el Driver JDBC de MySQL.\n\n"
                        + "Agregue mysql-connector-j.jar en la carpeta lib/ del proyecto y en Libraries de NetBeans.\n"
                        + "Ver README.md sección «Conector MySQL».\n\nDetalle: " + ex.getMessage());
            }
        } catch (SQLException ex) {
            conexion = null;
            if (mostrarDialogo) {
                Mensajes.error("No se pudo conectar a la base de datos.\n"
                        + "Verifique XAMPP/MySQL y que exista la BD db_horarios_unefa (ejecute database/db_horarios_unefa.sql).\n\n"
                        + "Detalle: " + ex.getMessage());
            }
        }
        return conexion;
    }

    /**
     * Cierra de manera segura el recurso de conexión activa liberando los sockets del pool de MySQL.
     */
    public void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException ex) {
            Mensajes.error("No se pudo cerrar la conexión.\n\nDetalle: " + ex.getMessage());
        }
    }
}

