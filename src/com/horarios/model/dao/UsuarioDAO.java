package com.horarios.model.dao;

import com.horarios.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de Acceso a Datos (DAO) para la entidad Usuario.
 * Administra las credenciales, roles y accesos del sistema de horarios.
 * * @author 
 * @version 1.0
 */
public class UsuarioDAO {

    /**
     * Registra de forma persistente un nuevo Usuario en el sistema relacional.
     *
     * @param u La entidad Usuario con credenciales y datos personales obligatorios.
     * @return El objeto Usuario integrado con su llave primaria incremental.
     * @throws SQLException Si hay un conflicto de base de datos o error de sintaxis.
     */
    public Usuario insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (username, password, rol, cedula, nombres, apellidos, estado) VALUES (?,?,?,?,?,?,1)";
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol());
            ps.setString(4, u.getCedula());
            ps.setString(5, u.getNombres());
            ps.setString(6, u.getApellidos());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setIdUsuario(rs.getInt(1));
                }
            }
            u.setEstado(1);
            return u;
        }
    }

    /**
     * Modifica las propiedades de un usuario activo en el sistema.
     *
     * @param u La entidad Usuario que contiene los nuevos datos a actualizar.
     * @return true si el registro fue localizado y modificado; false si no hubo cambios.
     * @throws SQLException Si el motor relacional rechaza la consulta.
     */
    public boolean actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuarios SET username=?, password=?, rol=?, cedula=?, nombres=?, apellidos=? WHERE id_usuario=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol());
            ps.setString(4, u.getCedula());
            ps.setString(5, u.getNombres());
            ps.setString(6, u.getApellidos());
            ps.setInt(7, u.getIdUsuario());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Localiza un usuario activo mapeando sus datos a través de su identificador numérico interno único.
     * Requerido por UsuarioController para búsquedas e integridad de perfiles.
     *
     * @param id La clave primaria única del usuario a buscar.
     * @return Instancia completa de Usuario si coincide; null si se encuentra inactivo o no existe.
     * @throws SQLException Si se suscita un fallo general en la transacción de lectura JDBC.
     */
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_usuario, username, password, rol, cedula, nombres, apellidos, estado FROM usuarios WHERE id_usuario=? AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Busca un usuario activo por su nombre de cuenta (username).
     *
     * @param username El nombre de inicio de sesión único del usuario.
     * @return Instancia completa de Usuario si coincide; null en caso contrario.
     * @throws SQLException Si el servidor relacional reporta fallos durante la lectura.
     */
    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT id_usuario, username, password, rol, cedula, nombres, apellidos, estado FROM usuarios WHERE LOWER(username)=LOWER(?) AND estado=1";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Busca un usuario por su nombre de cuenta (username), sin importar si está activo o inactivo.
     * Requerido por UsuarioController para el control de cuentas repetidas.
     *
     * @param username El nombre de inicio de sesión único del usuario a inspeccionar.
     * @return Instancia completa de Usuario si existe en el repositorio; null si no se halla ninguna coincidencia.
     * @throws SQLException Si el servidor relacional reporta fallos durante la lectura.
     */
    public Usuario buscarPorUsernameInclInactivo(String username) throws SQLException {
        String sql = "SELECT id_usuario, username, password, rol, cedula, nombres, apellidos, estado FROM usuarios WHERE LOWER(username)=LOWER(?)";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Remueve de la disponibilidad operativa un usuario mediante un borrado lógico (estado = 0).
     *
     * @param id La clave primaria de la fila que se desea inhabilitar.
     * @return true si la operación afectó la fila esperada; false en caso contrario.
     * @throws SQLException Si se interrumpe la conexión o falla el motor.
     */
    public boolean eliminarLogico(int id) throws SQLException {
        String sql = "UPDATE usuarios SET estado=0 WHERE id_usuario=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cambia el estado de un usuario de inactivo a activo (estado = 1).
     * Requerido por UsuarioController para reincorporar cuentas deshabilitadas.
     *
     * @param id El identificador numérico único del usuario que se desea reactivar.
     * @return true si el registro fue localizado y reactivado; false en caso contrario.
     * @throws SQLException Si ocurre un fallo en la comunicación JDBC con el motor MySQL.
     */
    public boolean reactivar(int id) throws SQLException {
        String sql = "UPDATE usuarios SET estado=1 WHERE id_usuario=?";
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recupera el listado completo de usuarios activos en el sistema.
     *
     * @return List de tipo Usuario con todas las entidades operativas.
     * @throws SQLException Si falla la consulta secuencial en la tabla física.
     */
    public List<Usuario> listarActivos() throws SQLException {
        String sql = "SELECT id_usuario, username, password, rol, cedula, nombres, apellidos, estado FROM usuarios WHERE estado=1 ORDER BY id_usuario";
        List<Usuario> lista = new ArrayList<>();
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
     * Recupera la totalidad de usuarios registrados sin filtros de exclusión por estado.
     *
     * @return List con todos los usuarios históricos almacenados.
     * @throws SQLException Si falla la lectura en la base de datos.
     */
    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT id_usuario, username, password, rol, cedula, nombres, apellidos, estado FROM usuarios ORDER BY id_usuario";
        List<Usuario> lista = new ArrayList<>();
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
     * Calcula la métrica total de usuarios que se encuentran operando activamente.
     *
     * @return El entero representativo de la cuenta agregada de filas válidas.
     * @throws SQLException Si el servidor relacional no puede resolver la función COUNT.
     */
    public int contarActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE estado=1";
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Reconstruye las propiedades de un objeto de negocio Usuario a partir de la fila del cursor JDBC.
     *
     * @param rs El cursor ResultSet activo y posicionado.
     * @return Una entidad Usuario mapeada con integridad de datos.
     * @throws SQLException Si una columna no concuerda o los tipos son incompatibles.
     */
    private static Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRol(rs.getString("rol"));
        u.setCedula(rs.getString("cedula"));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setEstado(rs.getInt("estado"));
        return u;
    }
}
