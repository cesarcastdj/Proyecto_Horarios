package com.horarios.model.dao;

import com.horarios.model.Asignatura;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de Acceso a Datos (DAO) para la entidad Asignatura.
 * Encapsula el ciclo de vida relacional y operaciones CRUD de las materias curriculares.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class AsignaturaDAO {

    /**
     * Registra de forma persistente una nueva Asignatura en el repositorio, fijando su estado en activo.
     *
     * @param a La entidad Asignatura provista de código de cátedra y carga horaria semanal.
     * @return El objeto Asignatura integrado con su clave primaria secuencial calculada.
     * @throws SQLException Si ocurre una colisión de claves únicas o interrupción en el motor.
     */
    public Asignatura insertar(Asignatura a) throws SQLException {
        // Query seguro estructurado para insertar asignaturas activas (estado = 1)
        String sql = "INSERT INTO asignaturas (codigo, nombre, horas_semanales, estado) VALUES (?,?,?,1)";
        // Abre canales seguros JDBC interceptando las llaves autonuméricas relacionales
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Asigna el código único institucional de la materia
            ps.setString(1, a.getCodigo());
            // Asigna la designación o nombre textual
            ps.setString(2, a.getNombre());
            // Asigna el tope de horas de clase a la semana
            ps.setInt(3, a.getHorasSemanales());
            // Ejecuta el insert físico en la tabla
            ps.executeUpdate();
            // Invoca al ResultSet encargado de leer la secuencia autogenerada
            try (ResultSet rs = ps.getGeneratedKeys()) {
                // Valida que el motor de base de datos retorne un registro con el ID asignado
                if (rs.next()) {
                    // Actualiza la propiedad en memoria de la entidad
                    a.setIdAsignatura(rs.getInt(1));
                }
            }
            // Setea formalmente el indicador de estado activo
            a.setEstado(1);
            // Devuelve el objeto integrado
            return a;
        }
    }

    /**
     * Modifica las especificaciones de una materia vigente basándose en su clave primaria.
     *
     * @param a La instancia de Asignatura modificada que contiene los nuevos datos de negocio.
     * @return true si los cambiosaron el registro; false si la materia está dada de baja.
     * @throws SQLException Si los datos mal formateados provocan rechazos en las restricciones.
     */
    public boolean actualizar(Asignatura a) throws SQLException {
        // Query de actualización filtrando por el ID único y estado operativo vigente
        String sql = "UPDATE asignaturas SET codigo=?, nombre=?, horas_semanales=? WHERE id_asignatura=? AND estado=1";
        // Provee aislamiento JDBC gestionando de manera limpia el cierre de buffers
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Asigna el código único institucional de la materia
            ps.setString(1, a.getCodigo());
            // Asigna la designación o nombre textual
            ps.setString(2, a.getNombre());
            // Asigna el tope de horas de clase a la semana
            ps.setInt(3, a.getHorasSemanales());
            // Vincula el ID numérico de la asignatura al parámetro WHERE
            ps.setInt(4, a.getIdAsignatura());
            // Ejecuta el comando evaluando el recuento de filas mutadas exitosamente
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Localiza una asignatura activa a través de su identificador numérico interno único.
     *
     * @param id La clave primaria única de la asignatura a buscar.
     * @return Instancia completa de Asignatura si coincide; null si se encuentra inactiva o no existe.
     * @throws SQLException Si se suscita un fallo general en la transacción de lectura JDBC.
     */
    public Asignatura buscarPorId(int id) throws SQLException {
        // Restringe el query exacto al ID y al cumplimiento de la vigencia lógica
        String sql = "SELECT * FROM asignaturas WHERE id_asignatura=? AND estado=1";
        // Provee aislamiento JDBC gestionando de manera limpia el cierre de buffers
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Setea el identificador en el índice del parámetro seguro
            ps.setInt(1, id);
            // Procesa la consulta abriendo el cursor de filas resultante
            try (ResultSet rs = ps.executeQuery()) {
                // Evalúa la presencia de registros y ejecuta la conversión si es afirmativo
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Recupera una cátedra del repositorio usando su nomenclatura alfanumérica única institucional.
     *
     * @param codigo La cadena descriptiva del código identificador de la asignatura.
     * @return La entidad Asignatura recuperada si tiene éxito; null en caso de inactividad o ausencia.
     * @throws SQLException Si el servidor interrumpe la fase de escaneo secuencial.
     */
    public Asignatura buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM asignaturas WHERE LOWER(codigo)=LOWER(?) AND estado=1";
        // Provee aislamiento JDBC gestionando de manera limpia el cierre de buffers
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Pasa la cadena del código al parámetro sanitizado
            ps.setString(1, codigo);
            // Procesa la consulta abriendo el cursor de filas resultante
            try (ResultSet rs = ps.executeQuery()) {
                // Evalúa la presencia de registros y ejecuta la conversión si es afirmativo
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Suspende operativamente una asignatura aplicando un borrado lógico (estado = 0).
     *
     * @param id El código numérico secuencial de la materia que será deshabilitada.
     * @return true si la fila cambió de estado correctamente; false si el identificador no coincide.
     * @throws SQLException Si se presentan fallos en las transacciones físicas del motor.
     */
    public boolean eliminarLogico(int id) throws SQLException {
        // Sentencia SQL encargada de fijar la inactividad del registro
        String sql = "UPDATE asignaturas SET estado=0 WHERE id_asignatura=?";
        // Provee aislamiento JDBC gestionando de manera limpia el cierre de buffers
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Setea el identificador en el índice del parámetro seguro
            ps.setInt(1, id);
            // Ejecuta el comando evaluando el recuento de filas mutadas exitosamente
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Extrae el compendio maestro de asignaturas vigentes habilitadas para la conformación de horarios.
     *
     * @return List de entidades Asignatura activas en el sistema.
     * @throws SQLException Si ocurre una desconexión crítica con el servidor.
     */
    public List<Asignatura> listarActivas() throws SQLException {
        // Sentencia SELECT filtrando exclusivamente registros en estado operativo activo (1)
        String sql = "SELECT * FROM asignaturas WHERE estado=1 ORDER BY id_asignatura";
        // Instancia la lista dinámica de retorno de negocio
        List<Asignatura> lista = new ArrayList<>();
        // Abre canales seguros JDBC interceptando las llaves autonuméricas relacionales
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            // Avanza el cursor del ResultSet mapeando las filas consecutivas halladas
            while (rs.next()) {
                // Incorpora la asignatura válida estructurada a la colección dinámica
                lista.add(mapear(rs));
            }
        }
        // Devuelve el pool finalizado
        return lista;
    }

    /**
     * Mapea el registro actual del cursor del ResultSet en una instancia estructurada del modelo Asignatura.
     *
     * @param rs El cursor ResultSet activo apuntando a una tupla con datos válidos.
     * @return Una entidad Asignatura con todas sus propiedades sincronizadas.
     * @throws SQLException Si una etiqueta de columna difiere o los tipos de datos son incompatibles.
     */
    private static Asignatura mapear(ResultSet rs) throws SQLException {
        // Instancia el objeto de negocio para poblarlo
        Asignatura a = new Asignatura();
        // Carga el identificador de clave primaria
        a.setIdAsignatura(rs.getInt("id_asignatura"));
        // Carga la codificación de la materia
        a.setCodigo(rs.getString("codigo"));
        // Carga la denominación académica
        a.setNombre(rs.getString("nombre"));
        // Carga el entero de horas asignadas
        a.setHorasSemanales(rs.getInt("horas_semanales"));
        a.setEstado(rs.getInt("estado"));
            // Devuelve el objeto integrado
        return a;
    }
}
