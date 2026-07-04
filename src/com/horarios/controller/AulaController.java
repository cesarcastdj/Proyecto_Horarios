package com.horarios.controller;

import com.horarios.model.Aula;
import com.horarios.model.dao.AulaDAO;
import com.horarios.util.ControladorBase;
import com.horarios.util.PermisosRol;
import com.horarios.util.PersistenciaConfig;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador encargado de gestionar el ciclo de vida y las operaciones CRUD 
 * de las entidades Aula. Soporta persistencia híbrida mediante base de datos 
 * (JDBC) o almacenamiento en memoria (List) según la configuración del sistema.
 * @author
 * @version 1.0
 */
public class AulaController extends ControladorBase {

    /** Lista para el almacenamiento de aulas en memoria cuando JDBC no está disponible. */
    private final List<Aula> aulas;

    /** Secuenciador numérico para generar identificadores únicos en memoria. */
    private int secuenciaId;

    /** Objeto de acceso a datos para la persistencia en base de datos relacional. */
    private final AulaDAO aulaDAO;

    /** Bandera indicadora del estado de disponibilidad de la conexión JDBC. */
    private final boolean jdbc;

    /**
     * Constructor por defecto. Inicializa los mecanismos de persistencia 
     * evaluando si la conexión JDBC se encuentra activa o disponible.
     */
    public AulaController() {
        // Evalúa la disponibilidad de la base de datos
        this.jdbc = PersistenciaConfig.isJdbcDisponible();
        // Asigna el DAO o la lista en memoria según corresponda
        this.aulaDAO = jdbc ? new AulaDAO() : null;
        this.aulas = jdbc ? null : new ArrayList<>();
        // Inicializa el contador para los IDs en memoria
        this.secuenciaId = 1;
    }

    /**
     * Registra una nueva aula en el sistema, validando que el código no esté duplicado.
     *
     * @param aula El objeto Aula con los datos a registrar.
     * @return El objeto Aula registrado con su ID asignado, o null si ocurre un error.
     */
    public Aula registrar(Aula aula) {
        // Restablece el estado de errores previo
        limpiarError();
        try {
            // Flujo de persistencia con Base de Datos (JDBC)
            if (jdbc) {
                // Validación de duplicidad por código de aula
                if (aulaDAO.buscarPorCodigo(aula.getCodigo()) != null) {
                    setUltimoError("El código de aula ya existe.");
                    auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_CREATE, "Código duplicado.", false);
            // Retorna null de forma segura ante un fallo de conexión o consulta
                    return null;
                }
                // Inserción en la base de datos y auditoría del proceso exitoso
                Aula c = aulaDAO.insertar(aula);
                auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_CREATE, "Aula " + c.getCodigo(), true);
                return c;
            }
        } catch (SQLException ex) {
            // Captura de excepciones SQL y registro del mensaje de error
            setUltimoError(ex.getMessage());
            // Retorna null de forma segura ante un fallo de conexión o consulta
            return null;
        }
        // Flujo de persistencia alternativo en Memoria (List)
        if (buscarPorCodigo(aula.getCodigo()) != null) {
            setUltimoError("El código de aula ya existe.");
            // Retorna null de forma segura ante un fallo de conexión o consulta
            return null;
        }
        // Asignación de ID autoincremental y estado activo (1)
        aula.setIdAula(secuenciaId++);
        aula.setEstado(1);
        aulas.add(aula);
        // Auditoría del registro en memoria
        auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_CREATE, "Aula " + aula.getCodigo(), true);
        return aula;
    }

    /**
     * Actualiza la información de un aula existente en el sistema.
     *
     * @param aulaActualizada El objeto Aula conteniendo las modificaciones correspondientes.
     * @return true si la actualización fue exitosa; false en caso contrario.
     */
    public boolean actualizar(Aula aulaActualizada) {
        // Restablece el estado de errores previo
        limpiarError();
        try {
            // Flujo de persistencia con Base de Datos (JDBC)
            if (jdbc) {
                Aula otro = aulaDAO.buscarPorCodigo(aulaActualizada.getCodigo());
                // Verifica que el código no esté tomado por un registro diferente
                if (otro != null && otro.getIdAula() != aulaActualizada.getIdAula()) {
                    setUltimoError("El código ya pertenece a otra aula.");
                    return false;
                }
                // Ejecuta la actualización en el DAO y genera la auditoría
                boolean ok = aulaDAO.actualizar(aulaActualizada);
                auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_UPDATE,
                        "Aula id=" + aulaActualizada.getIdAula(), ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Captura de excepciones SQL y registro del mensaje de error
            setUltimoError(ex.getMessage());
            return false;
        }
        // Flujo de actualización alternativo en Memoria (List)
        Aula existente = buscarPorId(aulaActualizada.getIdAula());
        // Verifica existencia y validez del estado (activo)
        if (existente == null || existente.getEstado() != 1) {
            setUltimoError("Aula no encontrada.");
            return false;
        }
        Aula otro = buscarPorCodigo(aulaActualizada.getCodigo());
        // Verifica duplicidad de código en el almacenamiento local
        if (otro != null && otro.getIdAula() != existente.getIdAula()) {
            setUltimoError("El código ya pertenece a otra aula.");
            return false;
        }
        // Sincronización de los nuevos valores en el objeto en memoria
        existente.setCodigo(aulaActualizada.getCodigo());
        existente.setDescripcion(aulaActualizada.getDescripcion());
        existente.setCapacidad(aulaActualizada.getCapacidad());
        // Registro de auditoría para la modificación en memoria
        auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_UPDATE, "Aula id=" + existente.getIdAula(), true);
        return true;
    }

    /**
     * Realiza la búsqueda de un aula utilizando su identificador único numérico.
     *
     * @param idAula El identificador único del aula.
     * @return El objeto Aula asociado al ID, o null si no se encuentra o está inactivo.
     */
    public Aula buscarPorId(int idAula) {
        try {
            // Flujo de persistencia con Base de Datos (JDBC)
            if (jdbc) {
                return aulaDAO.buscarPorId(idAula);
            }
        } catch (SQLException ex) {
            // Retorna null de forma segura ante un fallo de conexión o consulta
            return null;
        }
        // Iteración y filtrado en la lista en memoria (sólo registros con estado activo)
        for (Aula a : aulas) {
            if (a.getIdAula() == idAula && a.getEstado() == 1) {
                return a;
            }
        }
            // Retorna null de forma segura ante un fallo de conexión o consulta
        return null;
    }

    /**
     * Realiza la búsqueda de un aula utilizando su código identificador de texto.
     *
     * @param codigo El código único del aula a buscar.
     * @return El objeto Aula que coincide con el código, o null si no se encuentra.
     */
    public Aula buscarPorCodigo(String codigo) {
        // Validación de parámetro nulo para prevenir excepciones de puntero
        if (codigo == null) {
            // Retorna null de forma segura ante un fallo de conexión o consulta
            return null;
        }
        try {
            // Flujo de persistencia con Base de Datos (JDBC)
            if (jdbc) {
                return aulaDAO.buscarPorCodigo(codigo);
            }
        } catch (SQLException ex) {
            // Retorna null de forma segura ante un fallo de conexión o consulta
            return null;
        }
        // Iteración y filtrado en la lista en memoria (sólo registros con estado activo)
        for (Aula a : aulas) {
            if (a.getCodigo() != null && a.getCodigo().equalsIgnoreCase(codigo) && a.getEstado() == 1) {
                return a;
            }
        }
            // Retorna null de forma segura ante un fallo de conexión o consulta
        return null;
    }

    /**
     * Efectúa una baja o borrado lógico del aula en el sistema, cambiando su estado a 0.
     *
     * @param idAula El identificador único del aula a deshabilitar.
     * @return true si la baja lógica fue confirmada; false en caso contrario.
     */
    public boolean eliminarLogico(int idAula) {
        // Restablece el estado de errores previo
        limpiarError();
        try {
            // Flujo de persistencia con Base de Datos (JDBC)
            if (jdbc) {
                boolean ok = aulaDAO.eliminarLogico(idAula);
                auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_DELETE_LOGIC, "Aula id=" + idAula, ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Captura de excepciones SQL y registro del mensaje de error
            setUltimoError(ex.getMessage());
            return false;
        }
        // Modificación del estado del aula en memoria
        Aula existente = buscarPorId(idAula);
        if (existente == null) {
            setUltimoError("Aula no encontrada.");
            return false;
        }
        // Cambio de estado para inhabilitar el registro sin remover el objeto
        existente.setEstado(0);
        auditarCrud(PermisosRol.MOD_AULAS, BitacoraController.ACCION_DELETE_LOGIC, "Aula id=" + idAula, true);
        return true;
    }

    /**
     * Recupera todas las aulas que se encuentran actualmente en estado activo.
     *
     * @return Una lista (List) conteniendo las aulas de estado activo (1).
     */
    public List<Aula> listarActivas() {
        try {
            // Flujo de persistencia con Base de Datos (JDBC)
            if (jdbc) {
                return aulaDAO.listarActivas();
            }
        } catch (SQLException ex) {
            // Devuelve una lista vacía para evitar errores de puntero nulo en la vista/cliente
            return new ArrayList<>();
        }
        // Construcción de la lista de retorno filtrando elementos en memoria
        List<Aula> activas = new ArrayList<>();
        // Iteración y filtrado en la lista en memoria (sólo registros con estado activo)
        for (Aula a : aulas) {
            if (a.getEstado() == 1) {
                activas.add(a);
            }
        }
        return activas;
    }
}
