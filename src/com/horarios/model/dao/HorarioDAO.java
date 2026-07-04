package com.horarios.model.dao;

import com.horarios.model.Horario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de Acceso a Datos (DAO) para la entidad Horario.
 * Gobierna las transacciones de persistencia para la matriz de planificación horaria.
 * * @author 
 * @version 1.0
 */
public class HorarioDAO {

    /**
     * Inserta un bloque horario definitivo en la base de datos adjuntando auditoría básica.
     *
     * @param h La entidad Horario configurada con los parámetros y llaves foráneas correctas.
     * @return El objeto Horario consolidado provisto de su ID numérico relacional autogenerado.
     * @throws SQLException Si ocurre un cruce de datos o quiebre de restricciones relacionales.
     */
    public Horario insertar(Horario h) throws SQLException {
        String sql = "INSERT INTO horarios (id_docente, id_asignatura, id_aula, dia_semana, hora_inicio, hora_fin, usuario_creador, fecha_registro, estado) VALUES (?,?,?,?,?,?,?,?,1)";
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getIdDocente());
            ps.setInt(2, h.getIdAsignatura());
            ps.setInt(3, h.getIdAula());
            ps.setString(4, h.getDiaSemana());
            ps.setTime(5, h.getHoraInicio());
            ps.setTime(6, h.getHoraFin());
            ps.setInt(7, h.getUsuarioCreador());
            ps.setTimestamp(8, h.getFechaRegistro() != null ? h.getFechaRegistro() : new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    h.setIdHorario(rs.getInt(1));
                }
            }
            h.setEstado(1);
            return h;
        }
    }

    /**
     * Actualiza la distribución temporal o locación física de un bloque horario en el calendario activo.
     *
     * @param h El objeto Horario que contiene las mutaciones y la clave de búsqueda.
     * @return true si la modificación fue exitosa; false si la fila fue borrada o dada de baja.
     * @throws SQLException Si los bloques Time o IDs foráneos rompen la integridad estructural.
     */
    public boolean actualizar(Horario h) throws SQLException {
        String sql = "UPDATE horarios SET id_docente=?, id_asignatura=?, id_aula=?, dia_semana=?, hora_inicio=?, hora_fin=? WHERE id_horario=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, h.getIdDocente());
            ps.setInt(2, h.getIdAsignatura());
            ps.setInt(3, h.getIdAula());
            ps.setString(4, h.getDiaSemana());
            ps.setTime(5, h.getHoraInicio());
            ps.setTime(6, h.getHoraFin());
            ps.setInt(7, h.getIdHorario());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Extrae un bloque horario detallado basado en su identificador único del sistema.
     *
     * @param id El ID único de la fila de horario a inspeccionar.
     * @return Instancia de Horario mapeada; null si no existe o se encuentra desactivada por borrado.
     * @throws SQLException Si el canal de datos interrumpe la lectura de las columnas.
     */
    public Horario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM horarios WHERE id_horario=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Ejecuta una baja lógica sobre un bloque horario en la base de datos (estado = 0).
     *
     * @param id La clave del bloque horario que se desea desvincular del calendario.
     * @return true si el bloque cambió de estado de forma satisfactoria; false en caso contrario.
     * @throws SQLException Si el miembro de base de datos interrumpe la actualización.
     */
    public boolean eliminarLogico(int id) throws SQLException {
        String sql = "UPDATE horarios SET estado=0 WHERE id_horario=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recupera el catálogo maestro con todos los bloques horarios activos presentes en el sistema.
     *
     * @return List de entidades Horario activas presentes en el sistema.
     * @throws SQLException Si el servidor relacional sufre una desconexión o interrupción.
     */
    public List<Horario> listarActivos() throws SQLException {
        return listarConFiltro("SELECT * FROM horarios WHERE estado=1 ORDER BY id_horario");
    }

    /**
     * Recupera la planificación horaria completa asignada de forma exclusiva a un docente específico.
     *
     * @param idDocente El identificador único numérico del docente evaluado.
     * @return List conteniendo los bloques horarios ocupados por el docente.
     * @throws SQLException Si ocurre una anomalía en la consulta indexada.
     */
    public List<Horario> listarActivosPorDocente(int idDocente) throws SQLException {
        return listarConFiltro("SELECT * FROM horarios WHERE estado=1 AND id_docente=" + idDocente);
    }

    /**
     * Cuenta la cantidad de bloques horarios activos asignados a un docente específico.
     * Requerido por el HorarioController para el control de carga horaria.
     *
     * @param idDocente El identificador numérico del docente bajo inspección.
     * @return El total entero de registros horarios vigentes asociados al docente.
     * @throws SQLException Si la consulta agregada falla en el servidor relacional.
     */
    public int contarActivosPorDocente(int idDocente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM horarios WHERE estado=1 AND id_docente=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Recupera la planificación completa de bloques horarios asociados a una materia académica activa.
     *
     * @param idAsignatura El identificador numérico de la asignatura analizada.
     * @return List conteniendo los bloques horarios ocupados por la asignatura.
     * @throws SQLException Si ocurre una anomalía en la consulta indexada JDBC.
     */
    public List<Horario> listarActivosPorAsignatura(int idAsignatura) throws SQLException {
        return listarConFiltro("SELECT * FROM horarios WHERE estado=1 AND id_asignatura=" + idAsignatura);
    }

    /**
     * Recupera la planificación de uso y ocupación de un ambiente físico o aula determinada.
     *
     * @param idAula El identificador numérico correlativo del aula analizada.
     * @return List de tipo Horario con las asignaciones horarias vinculadas al aula.
     * @throws SQLException Si falla el escaneo en la tabla relacional de horarios.
     */
    public List<Horario> listarActivosPorAula(int idAula) throws SQLException {
        return listarConFiltro("SELECT * FROM horarios WHERE estado=1 AND id_aula=" + idAula);
    }

    /**
     * Recupera todas las asignaciones horarias que corresponden a un día específico de la semana académica.
     *
     * @param dia Nombre textual del día a consultar (ej. "LUNES", "MARTES").
     * @return List conteniendo todos los bloques horarios activos agendados en ese día particular.
     * @throws SQLException Si ocurre un error en la comunicación con el servidor relacional.
     */
    public List<Horario> listarActivosPorDia(String dia) throws SQLException {
        String sql = "SELECT * FROM horarios WHERE estado=1 AND UPPER(dia_semana)=UPPER(?)";
        List<Horario> lista = new ArrayList<>();
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, dia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Método utilitario privado encargado de automatizar la ejecución de listados basados en filtros simples.
     *
     * @param sql La consulta estructurada SELECT completa a ser ejecutada.
     * @return Una colección dinámica poblada con los objetos Horario recuperados.
     * @throws SQLException Si ocurre una interrupción en el flujo de lectura relacional.
     */
    private List<Horario> listarConFiltro(String sql) throws SQLException {
        List<Horario> lista = new ArrayList<>();
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Mapea el registro actual del cursor del ResultSet en una instancia estructurada del modelo Horario.
     *
     * @param rs El cursor ResultSet activo apuntando a una tupla válida.
     * @return Una entidad Horario con todas sus propiedades y llaves foráneas pobladas.
     * @throws SQLException Si una etiqueta de columna no existe o se incurre en incompatibilidad de tipos.
     */
    private static Horario mapear(ResultSet rs) throws SQLException {
        Horario h = new Horario();
        h.setIdHorario(rs.getInt("id_horario"));
        h.setIdDocente(rs.getInt("id_docente"));
        h.setIdAsignatura(rs.getInt("id_asignatura"));
        h.setIdAula(rs.getInt("id_aula"));
        h.setDiaSemana(rs.getString("dia_semana"));
        h.setHoraInicio(rs.getTime("hora_inicio"));
        h.setHoraFin(rs.getTime("hora_fin"));
        h.setUsuarioCreador(rs.getInt("usuario_creador"));
        h.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        h.setEstado(rs.getInt("estado"));
        return h;
    }
}
