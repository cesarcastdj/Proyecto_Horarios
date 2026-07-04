package com.horarios.model.dao;

import com.horarios.util.Conexion;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Clase utilitaria final encargada de centralizar la provisión de conexiones JDBC.
 * Simplifica la obtención del canal de comunicación activo con la base de datos relacional MySQL
 * y unifica el lanzamiento de excepciones descriptivas en caso de fallos en el pool o estado del servidor.
 * * @author 
 * @version 1.0
 */
public final class DaoUtil {

    /**
     * Constructor privado e inaccesible.
     * Al ser una clase utilitaria compuesta estrictamente de métodos estáticos, se bloquea su instanciación
     * externa para evitar consumos innecesarios de memoria.
     */
    private DaoUtil() {
    }

    /**
     * Provee una conexión activa a la base de datos MySQL delegando en el Singleton del sistema.
     * Analiza la validez del recurso devuelto antes de cederlo a los componentes DAO invocadores.
     *
     * @return Una instancia de java.sql.Connection lista para preparar transacciones o sentencias.
     * @throws SQLException Si la instancia de conexión es nula, sugiriendo fallos en el servicio local o script.
     */
    public static Connection conexion() throws SQLException {
        // Solicita el recurso Connection a la instancia única del despachador de conexiones
        Connection c = Conexion.getInstancia().getConexion();
        // Cláusula de salvaguarda: si el objeto retornado no fue inicializado de forma correcta
        if (c == null) {
            // Dispara una interrupción controlada con instrucciones explícitas de diagnóstico técnico
            throw new SQLException("Sin conexión a MySQL. Verifique XAMPP y el script database/db_horarios_unefa.sql");
        }
        // Devuelve el canal de datos verificado y abierto al DAO solicitante
        return c;
    }
}
