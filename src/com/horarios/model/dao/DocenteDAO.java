package com.horarios.model.dao;

import com.horarios.model.Docente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de Acceso a Datos (DAO) para la entidad Docente.
 * Encapsula la persistencia relacional completa del personal docente del sistema.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class DocenteDAO {

    /**
     * Registra un nuevo Docente en el repositorio de datos fijando su disponibilidad en activo.
     *
     * @param d La entidad Docente con la información personal obligatoria rellena.
     * @return El objeto Docente persistido provisto de su ID autonumérico único.
     * @throws SQLException Si ocurre una duplicidad de clave exclusiva o error físico en el motor.
     */
    public Docente insertar(Docente d) throws SQLException {
        String sql = "INSERT INTO docentes (cedula, nombres, apellidos, correo, telefono, estado) VALUES (?,?,?,?,?,1)";
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getCedula());
            ps.setString(2, d.getNombres());
            ps.setString(3, d.getApellidos());
            ps.setString(4, d.getCorreo());
            ps.setString(5, d.getTelefono());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setIdDocente(rs.getInt(1));
                }
            }
            d.setEstado(1);
            return d;
        }
    }

    /**
     * Modifica los datos personales e institucionales de un docente activo en base a su ID.
     *
     * @param d El objeto Docente con los nuevos parámetros y la clave primaria de referencia.
     * @return true si los cambios se consolidaron en el registro; false si no se ubicó o está dado de baja.
     * @throws SQLException Si el servidor rechaza la consulta debido a datos mal formateados.
     */
    public boolean actualizar(Docente d) throws SQLException {
        String sql = "UPDATE docentes SET cedula=?, nombres=?, apellidos=?, correo=?, telefono=? WHERE id_docente=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, d.getCedula());
            ps.setString(2, d.getNombres());
            ps.setString(3, d.getApellidos());
            ps.setString(4, d.getCorreo());
            ps.setString(5, d.getTelefono());
            ps.setInt(6, d.getIdDocente());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Localiza un docente activo mapeando sus datos a través de su identificador numérico interno único.
     * Requerido por el DocenteController para la integridad y renderizado de perfiles de docentes.
     *
     * @param id La clave primaria única del docente a buscar.
     * @return Instancia completa de Docente si coincide; null si se encuentra inactivo o no existe.
     * @throws SQLException Si se suscita un fallo general en la transacción de lectura JDBC.
     */
    public Docente buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM docentes WHERE id_docente=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Localiza un docente activo utilizando su número de cédula legal de identidad.
     *
     * @param cedula La cadena textual representativa de la cédula del docente.
     * @return Instancia de Docente si coincide con la búsqueda exacta; null en caso de no encontrarse.
     * @throws SQLException Si el motor reporta interrupciones durante la fase de lectura.
     */
    public Docente buscarPorCedula(String cedula) throws SQLException {
        String sql = "SELECT * FROM docentes WHERE cedula=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Localiza un docente en el repositorio utilizando su número de cédula, omitiendo el filtro de estado lógico.
     * Requerido por el DocenteController para validaciones estrictas de unicidad.
     *
     * @param cedula La cadena textual representativa de la cédula del docente.
     * @return Instancia completa de Docente si existe; null en caso de no encontrarse.
     * @throws SQLException Si el motor reporta interrupciones durante la fase de lectura.
     */
    public Docente buscarPorCedulaInclInactivo(String cedula) throws SQLException {
        String sql = "SELECT * FROM docentes WHERE cedula=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Docente buscarPorIdInclInactivo(int id) throws SQLException {
        String sql = "SELECT * FROM docentes WHERE id_docente=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean reactivar(int id) throws SQLException {
        String sql = "UPDATE docentes SET estado=1 WHERE id_docente=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Remueve de manera lógica un registro de docente en el sistema (estado = 0).
     *
     * @param id El código entero del docente cuya vinculación será suspendida.
     * @return true si la fila cambió de estado correctamente; false en caso contrario.
     * @throws SQLException Si el manejador relacional interrumpe la ejecución del comando.
     */
    public boolean eliminarLogico(int id) throws SQLException {
        String sql = "UPDATE docentes SET estado=0 WHERE id_docente=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Extrae el catálogo global de docentes operativos y activos en la institución.
     *
     * @return List de objetos Docente ordenados de forma ascendente según su orden de registro.
     * @throws SQLException Si la lectura secuencial falla o se cancela el proceso en el servidor.
     */
    public List<Docente> listarActivos() throws SQLException {
        String sql = "SELECT * FROM docentes WHERE estado=1 ORDER BY id_docente";
        List<Docente> lista = new ArrayList<>();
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
     * Mapea una fila individual obtenida de una consulta a una instancia del modelo Docente.
     *
     * @param rs El cursor ResultSet activo apuntando a una fila con datos válidos.
     * @return Un objeto Docente con todas sus propiedades sincronizadas.
     * @throws SQLException Si los nombres de los campos no existen o difieren en tipos de datos.
     */
    private static Docente mapear(ResultSet rs) throws SQLException {
        Docente d = new Docente();
        d.setIdDocente(rs.getInt("id_docente"));
        d.setCedula(rs.getString("cedula"));
        d.setNombres(rs.getString("nombres"));
        d.setApellidos(rs.getString("apellidos"));
        d.setCorreo(rs.getString("correo"));
        d.setTelefono(rs.getString("telefono"));
        d.setEstado(rs.getInt("estado"));
        return d;
    }
}
