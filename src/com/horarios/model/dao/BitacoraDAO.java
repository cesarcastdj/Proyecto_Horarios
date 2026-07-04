package com.horarios.model.dao;

import com.horarios.model.RegistroBitacora;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de Acceso a Datos (DAO) para el subsistema de Auditoría y Bitácora.
 * Canaliza la inserción directa e irrevocable de trazas de eventos del sistema,
 * errores de seguridad y actividades CRUD, permitiendo leer el histórico bajo restricciones de paginación.
 * * @author 
 * @version 1.0
 */
public class BitacoraDAO {

    /**
     * Registra un nuevo evento de auditoría en la tabla histórica de la bitácora.
     * Gestiona de manera robusta el almacenamiento del ID de usuario admitiendo valores nulos
     * en escenarios donde la acción sea anónima o constituya un fallo de autenticación.
     *
     * @param r El objeto RegistroBitacora que aloja la descripción técnica del suceso.
     * @throws SQLException Si el motor relacional rechaza la inserción o falla la comunicación.
     */
    public void insertar(RegistroBitacora r) throws SQLException {
        // Sentencia SQL parametrizada de inserción pura (no requiere recuperar claves incrementales)
        String sql = "INSERT INTO bitacora (fecha_hora, id_usuario, username, rol, accion, modulo, detalle, exito) VALUES (?,?,?,?,?,?,?,?)";
        // Prepara los canales de ejecución estructurados de JDBC
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Convierte la instancia LocalDateTime de Java en un objeto Timestamp apto para SQL
            ps.setTimestamp(1, Timestamp.valueOf(r.getFechaHora()));
            // Control crítico de nulidad: evalúa si hay una sesión de usuario vinculada
            if (r.getIdUsuario() != null) {
                // Enlaza el valor numérico entero del ID de usuario
                ps.setInt(2, r.getIdUsuario());
            } else {
                // Si es nulo, setea el campo explícitamente como NULL de tipo INTEGER en la base de datos
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            // Setea la cuenta textual del operador
            ps.setString(3, r.getUsername());
            // Setea el rol jerárquico bajo el cual operaba
            ps.setString(4, r.getRol());
            // Setea la acción o evento desencadenado
            ps.setString(5, r.getAccion());
            // Setea la capa funcional o módulo origen
            ps.setString(6, r.getModulo());
            // Setea el mensaje narrativo o traza de excepción asociada
            ps.setString(7, r.getDetalle());
            // Almacena la bandera de éxito convirtiendo el booleano en una marca numérica (1 o 0)
            ps.setInt(8, r.isExito() ? 1 : 0);
            // Ejecuta el insert de auditoría de forma permanente
            ps.executeUpdate();
        }
    }

    /**
     * Consulta las trazas cronológicas de auditoría ordenándolas desde el suceso más reciente.
     * Aplica un límite estricto de lectura (TOP/LIMIT 5000) para salvaguardar el rendimiento 
     * y el desbordamiento de memoria del servidor en entornos de producción densos.
     *
     * @return Una lista no modificable o secuencial conteniendo las líneas de bitácora recuperadas.
     * @throws SQLException Si ocurre una degradación en la consulta o falla estructural del servidor.
     */
    public List<RegistroBitacora> listarOrdenFechaDesc() throws SQLException {
        // Consulta SQL parametrizada con orden descendente y tope de seguridad de filas
        String sql = "SELECT * FROM bitacora ORDER BY fecha_hora DESC LIMIT 5000";
        // Inicializa la colección dinámica receptora
        List<RegistroBitacora> lista = new ArrayList<>();
        // Gestiona la apertura de los recursos concurrentes del cursor JDBC
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            // Recorre secuencialmente las líneas de auditoría provistas por el motor
            while (rs.next()) {
                // Instancia el objeto receptor para cada iteración de fila
                RegistroBitacora r = new RegistroBitacora();
                // Extrae e inyecta la clave primaria secuencial del log
                r.setIdEvento(rs.getInt("id_evento"));
                // Extrae el objeto temporal Timestamp de la fila
                Timestamp ts = rs.getTimestamp("fecha_hora");
                // Convierte el Timestamp a LocalDateTime, controlando caídas de nulidad con el reloj actual
                r.setFechaHora(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
                // Recupera el ID de usuario de forma primitiva
                int idU = rs.getInt("id_usuario");
                // Utiliza wasNull() para discernir si el entero extraído corresponde a un NULL real de la BD
                r.setIdUsuario(rs.wasNull() ? null : idU);
                // Extrae e inyecta la cuenta de acceso
                r.setUsername(rs.getString("username"));
                // Extrae e inyecta el rol del operario
                r.setRol(rs.getString("rol"));
                // Extrae e inyecta el token descriptor del evento
                r.setAccion(rs.getString("accion"));
                // Extrae e inyecta la sección del sistema afectada
                r.setModulo(rs.getString("modulo"));
                // Extrae e inyecta los detalles específicos del log
                r.setDetalle(rs.getString("detalle"));
                // Evalúa el entero numérico para reconstruir el estado booleano de éxito
                r.setExito(rs.getInt("exito") == 1);
                // Incorpora la entidad completamente mapeada a la lista de retorno
                lista.add(r);
            }
        }
        // Devuelve el pool de auditoría extraído con éxito
        return lista;
    }
}
