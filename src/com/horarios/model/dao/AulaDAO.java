package com.horarios.model.dao;

import com.horarios.model.Aula;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de Acceso a Datos (DAO) para la entidad Aula.
 * Encapsula la lógica JDBC necesaria para interactuar con la persistencia relacional,
 * permitiendo administrar la infraestructura física (aulas, laboratorios) del sistema académico.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class AulaDAO {

    /**
     * Almacena un nuevo registro de Aula física en el sistema de manera persistente.
     *
     * @param a La entidad Aula con las especificaciones físicas de aforo y codificación.
     * @return El objeto Aula modificado con su llave primaria incremental inyectada por el motor.
     * @throws SQLException Si hay un conflicto de base de datos o error sintáctico.
     */
    public Aula insertar(Aula a) throws SQLException {
        // Define el string SQL de inserción forzando el estado activo por defecto
        String sql = "INSERT INTO aulas (codigo, descripcion, capacidad, estado) VALUES (?,?,?,1)";
        // Abre la conexión y solicita que se capturen las claves auto-incrementales resultantes
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Asigna el código identificador único del espacio
            ps.setString(1, a.getCodigo());
            // Asigna el detalle del ambiente o aula
            ps.setString(2, a.getDescripcion());
            // Asigna el aforo o capacidad estudiantil permitida
            ps.setInt(3, a.getCapacidad());
            // Dispara la ejecución del insert en el motor relacional
            ps.executeUpdate();
            // Abre el recurso secundario para capturar la clave primaria asignada por la secuencia
            try (ResultSet rs = ps.getGeneratedKeys()) {
                // Valida que el motor haya devuelto un ID correlativo válido
                if (rs.next()) {
                    // Establece el entero recuperado en la instancia de memoria
                    a.setIdAula(rs.getInt(1));
                }
            }
            // Inicializa el estado en el objeto a su equivalente activo
            a.setEstado(1);
            // Retorna la instancia persistida de forma íntegra
            return a;
        }
    }

    /**
     * Modifica las propiedades estructurales de un aula que se encuentre activa.
     *
     * @param a La entidad Aula que contiene el identificador clave y los datos a guardar.
     * @return true si el registro fue localizado y actualizado; false si no hubo filas afectadas.
     * @throws SQLException Si el motor rechaza la operación por violaciones o fallos físicos.
     */
    public boolean actualizar(Aula a) throws SQLException {
        // Sentencia SQL encargada de modificar las celdas descriptivas de un aula vigente
        String sql = "UPDATE aulas SET codigo=?, descripcion=?, capacidad=? WHERE id_aula=? AND estado=1";
        // Provee y asegura el correcto cierre de los recursos JDBC de conectividad
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Asigna el código identificador único del espacio
            ps.setString(1, a.getCodigo());
            // Asigna el detalle del ambiente o aula
            ps.setString(2, a.getDescripcion());
            // Asigna el aforo o capacidad estudiantil permitida
            ps.setInt(3, a.getCapacidad());
            // Vincula la clave primaria de restricción para el bloque WHERE
            ps.setInt(4, a.getIdAula());
            // Ejecuta la sentencia y valida el recuento de filas modificadas en el servidor
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Localiza un aula activa mapeando sus datos a través de su identificador numérico interno.
     *
     * @param idLa clave primaria única del aula a buscar.
     * @return Instancia completa de Aula si coincide; null si se encuentra inactiva o no existe.
     * @throws SQLException Si se suscita un fallo general en la transacción de lectura JDBC.
     */
    public Aula buscarPorId(int id) throws SQLException {
        // Filtro de consulta exacta por clave primaria para registros de aulas vigentes
        String sql = "SELECT * FROM aulas WHERE id_aula=? AND estado=1";
        // Provee y asegura el correcto cierre de los recursos JDBC de conectividad
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Setea el identificador buscado en el índice del parámetro seguro
            ps.setInt(1, id);
            // Ejecuta el query abriendo el canal ResultSet resultante
            try (ResultSet rs = ps.executeQuery()) {
                // Evalúa la presencia de registros y gatilla la conversión si es afirmativo
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Busca un ambiente físico en el sistema utilizando su nomenclatura o código institucional.
     *
     * @param codigo La nomenclatura o código único del aula a inspeccionar.
     * @return Una entidad Aula parametrizada si tiene éxito; null si el código no existe o está dada de baja.
     * @throws SQLException Si ocurre un error inesperado en la transacción de lectura.
     */
    public Aula buscarPorCodigo(String codigo) throws SQLException {
        // Consulta SQL insensible a mayúsculas/minúsculas mediante la función LOWER del estándar SQL
        String sql = "SELECT * FROM aulas WHERE LOWER(codigo)=LOWER(?) AND estado=1";
        // Provee y asegura el correcto cierre de los recursos JDBC de conectividad
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Enlaza la cadena de búsqueda sanitizándola de inyecciones maliciosas
            ps.setString(1, codigo);
            // Ejecuta el query abriendo el canal ResultSet resultante
            try (ResultSet rs = ps.executeQuery()) {
                // Evalúa la presencia de registros y gatilla la conversión si es afirmativo
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Remueve de la disponibilidad operativa un aula mediante un borrado lógico (estado = 0).
     *
     * @param id La clave primaria de la fila que se desea inhabilitar.
     * @return true si la operación de baja lógica afectó la fila esperada; false en caso contrario.
     * @throws SQLException Si se interrumpe la conexión o falla el constraint.
     */
    public boolean eliminarLogico(int id) throws SQLException {
        // Consulta SQL encargada de deshabilitar de las vistas operativas el registro de infraestructura
        String sql = "UPDATE aulas SET estado=0 WHERE id_aula=?";
        // Provee y asegura el correcto cierre de los recursos JDBC de conectividad
        try (Connection cn = DaoUtil.conexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            // Setea el identificador buscado en el índice del parámetro seguro
            ps.setInt(1, id);
            // Ejecuta la sentencia y valida el recuento de filas modificadas en el servidor
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recupera el listado completo de aulas aptas para albergar clases y planificar horarios.
     *
     * @return List de tipo Aula con todas las entidades activas ordenadas secuencialmente.
     * @throws SQLException Si falla el escaneo secuencial en la tabla física de aulas.
     */
    public List<Aula> listarActivas() throws SQLException {
        // Sentencia SQL de ordenamiento secuencial por clave primaria para registros activos
        String sql = "SELECT * FROM aulas WHERE estado=1 ORDER BY id_aula";
        // Instancia el contenedor dinámico de transporte
        List<Aula> lista = new ArrayList<>();
        // Abre la conexión y solicita que se capturen las claves auto-incrementales resultantes
        try (Connection cn = DaoUtil.conexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            // Lee cíclicamente los registros del ResultSet mientras existan filas siguientes
            while (rs.next()) {
                // Realiza la conversión y añade el aula válida a la lista dinámica
                lista.add(mapear(rs));
            }
        }
        // Devuelve la lista de registros listos para el renderizador de componentes visuales
        return lista;
    }

    /**
     * Reconstruye las propiedades de un objeto de negocio Aula a partir de la fila actual del cursor JDBC.
     *
     * @param rs El cursor ResultSet activo y posicionado.
     * @return Una entidad Aula mapeada con integridad de datos.
     * @throws SQLException Si una etiqueta de columna no concuerda o los tipos son incompatibles.
     */
    private static Aula mapear(ResultSet rs) throws SQLException {
        // Crea la instancia limpia destinada al negocio
        Aula a = new Aula();
        // Extrae e inyecta la clave primaria identificadora
        a.setIdAula(rs.getInt("id_aula"));
        // Extrae e inyecta el código alfanumérico institucional
        a.setCodigo(rs.getString("codigo"));
        // Extrae e inyecta el texto descriptivo del ambiente
        a.setDescripcion(rs.getString("descripcion"));
        a.setCapacidad(rs.getInt("capacidad"));
        // Extrae e inyecta el indicador de vigencia actual
        a.setEstado(rs.getInt("estado"));
            // Retorna la instancia persistida de forma íntegra
        return a;
    }
}
