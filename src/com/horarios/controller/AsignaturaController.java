package com.horarios.controller;

import com.horarios.model.Asignatura;
import com.horarios.model.dao.AsignaturaDAO;
import com.horarios.util.ControladorBase;
import com.horarios.util.PermisosRol;
import com.horarios.util.PersistenciaConfig;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador que gestiona la lógica de negocio y las operaciones CRUD 
 * para las asignaturas del sistema. Implementa una estrategia de persistencia 
 * dual, permitiendo operar a través de base de datos relacional (JDBC) o en 
 * memoria (List) dependiendo de la configuración del entorno.
 * * @author 
 * @version 1.0
 */
public class AsignaturaController extends ControladorBase {

    /** Colección de asignaturas almacenadas en memoria como alternativa a JDBC. */
    private final List<Asignatura> asignaturas;

    /** Generador numérico para asignar identificadores secuenciales únicos en memoria. */
    private int secuenciaId;

    /** Objeto de acceso a datos para la interacción con la base de datos relacional. */
    private final AsignaturaDAO asignaturaDAO;

    /** Bandera lógica que determina si la persistencia JDBC está activa. */
    private final boolean jdbc;

    /**
     * Constructor predeterminado de la clase. Evalúa la disponibilidad del servicio 
     * JDBC e inicializa el mecanismo de almacenamiento correspondiente.
     */
    public AsignaturaController() {
        // Verifica si los servicios de base de datos están disponibles
        this.jdbc = PersistenciaConfig.isJdbcDisponible();
        // Inicializa el DAO o la lista local según la disponibilidad de la conexión
        this.asignaturaDAO = jdbc ? new AsignaturaDAO() : null;
        this.asignaturas = jdbc ? null : new ArrayList<>();
        // Establece el valor inicial de la secuencia para identificadores en memoria
        this.secuenciaId = 1;
    }

    /**
     * Registra una nueva asignatura en el sistema, validando la unicidad del código.
     *
     * @param asignatura El objeto Asignatura con los datos a ingresar.
     * @return El objeto Asignatura registrado y persistido, o null si el proceso falla.
     */
    public Asignatura registrar(Asignatura asignatura) {
        // Limpia cualquier estado de error registrado previamente en el controlador base
        limpiarError();
        try {
            // Flujo operativo empleando Base de Datos (JDBC)
            if (jdbc) {
                // Validación para evitar duplicidad del código identificador
                if (asignaturaDAO.buscarPorCodigo(asignatura.getCodigo()) != null) {
                    setUltimoError("El código de asignatura ya existe.");
                    auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_CREATE, "Código duplicado.", false);
            // Retorna un valor nulo de manera segura si la consulta falla
                    return null;
                }
                // Persiste la entidad y registra la acción de forma exitosa en la bitácora
                Asignatura c = asignaturaDAO.insertar(asignatura);
                auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_CREATE, "Asignatura " + c.getCodigo(), true);
                return c;
            }
        } catch (SQLException ex) {
            // Captura errores del motor de base de datos y los audita como fallidos
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_CREATE, ex.getMessage(), false);
            // Retorna un valor nulo de manera segura si la consulta falla
            return null;
        }
        // Flujo operativo alternativo en memoria (List)
        if (buscarPorCodigo(asignatura.getCodigo()) != null) {
            setUltimoError("El código de asignatura ya existe.");
            // Retorna un valor nulo de manera segura si la consulta falla
            return null;
        }
        // Asignación de identificador único autoincremental y estado inicial activo (1)
        asignatura.setIdAsignatura(secuenciaId++);
        asignatura.setEstado(1);
        asignaturas.add(asignatura);
        // Auditoría del registro completado localmente en memoria
        auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_CREATE, "Asignatura " + asignatura.getCodigo(), true);
        return asignatura;
    }

    /**
     * Modifica los datos de una asignatura existente en el sistema.
     *
     * @param asignaturaActualizada El objeto Asignatura con la información modificada.
     * @return true si los cambios se aplicaron exitosamente; false en caso de error.
     */
    public boolean actualizar(Asignatura asignaturaActualizada) {
        // Limpia cualquier estado de error registrado previamente en el controlador base
        limpiarError();
        try {
            // Flujo operativo empleando Base de Datos (JDBC)
            if (jdbc) {
                Asignatura otro = asignaturaDAO.buscarPorCodigo(asignaturaActualizada.getCodigo());
                // Valida que el código no esté siendo utilizado por un registro con ID diferente
                if (otro != null && otro.getIdAsignatura() != asignaturaActualizada.getIdAsignatura()) {
                    setUltimoError("El código ya pertenece a otra asignatura.");
                    return false;
                }
                // Actualiza los datos mediante el DAO y registra el resultado en la bitácora
                boolean ok = asignaturaDAO.actualizar(asignaturaActualizada);
        // Auditoría del proceso de modificación local exitoso
                auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_UPDATE,
                        "Asignatura id=" + asignaturaActualizada.getIdAsignatura(), ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Captura errores del motor de base de datos y los audita como fallidos
            setUltimoError(ex.getMessage());
            return false;
        }
        // Flujo de actualización alternativo en memoria (List)
        Asignatura existente = buscarPorId(asignaturaActualizada.getIdAsignatura());
        // Verifica que la asignatura exista localmente y su estado sea activo
        if (existente == null || existente.getEstado() != 1) {
            setUltimoError("Asignatura no encontrada.");
            return false;
        }
        Asignatura otro = buscarPorCodigo(asignaturaActualizada.getCodigo());
        // Controla la duplicidad de códigos en la lista de memoria
        if (otro != null && otro.getIdAsignatura() != existente.getIdAsignatura()) {
            setUltimoError("El código ya pertenece a otra asignatura.");
            return false;
        }
        // Sobrescribe los valores del objeto en memoria con la nueva información
        existente.setCodigo(asignaturaActualizada.getCodigo());
        existente.setNombre(asignaturaActualizada.getNombre());
        existente.setHorasSemanales(asignaturaActualizada.getHorasSemanales());
        // Auditoría del proceso de modificación local exitoso
        auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_UPDATE,
                "Asignatura id=" + existente.getIdAsignatura(), true);
        return true;
    }

    /**
     * Busca una asignatura a partir de su identificador numérico único.
     *
     * @param idAsignatura El identificador numérico de la asignatura.
     * @return La instancia de Asignatura que coincide con el ID, o null si no se localiza.
     */
    public Asignatura buscarPorId(int idAsignatura) {
        try {
            // Flujo operativo empleando Base de Datos (JDBC)
            if (jdbc) {
                return asignaturaDAO.buscarPorId(idAsignatura);
            }
        } catch (SQLException ex) {
            // Captura errores del motor de base de datos y los audita como fallidos
            setUltimoError(ex.getMessage());
            // Retorna un valor nulo de manera segura si la consulta falla
            return null;
        }
        // Búsqueda lineal en la lista en memoria filtrando por estado activo (1)
        for (Asignatura a : asignaturas) {
            if (a.getIdAsignatura() == idAsignatura && a.getEstado() == 1) {
                return a;
            }
        }
            // Retorna un valor nulo de manera segura si la consulta falla
        return null;
    }

    /**
     * Busca una asignatura según su código identificador textual.
     *
     * @param codigo El código exclusivo de la asignatura.
     * @return La instancia de Asignatura que coincide con el código, o null si no existe.
     */
    public Asignatura buscarPorCodigo(String codigo) {
        // Prevención ante valores nulos entrantes
        if (codigo == null) {
            // Retorna un valor nulo de manera segura si la consulta falla
            return null;
        }
        try {
            // Flujo operativo empleando Base de Datos (JDBC)
            if (jdbc) {
                return asignaturaDAO.buscarPorCodigo(codigo);
            }
        } catch (SQLException ex) {
            // Retorna un valor nulo de manera segura si la consulta falla
            return null;
        }
        // Búsqueda lineal en la lista en memoria filtrando por estado activo (1)
        for (Asignatura a : asignaturas) {
            if (a.getCodigo() != null && a.getCodigo().equalsIgnoreCase(codigo) && a.getEstado() == 1) {
                return a;
            }
        }
            // Retorna un valor nulo de manera segura si la consulta falla
        return null;
    }

    /**
     * Ejecuta una baja lógica en el sistema cambiando el estado de la asignatura a 0.
     *
     * @param idAsignatura El identificador de la asignatura a inhabilitar.
     * @return true si la operación se concretó correctamente; false si falla.
     */
    public boolean eliminarLogico(int idAsignatura) {
        // Limpia cualquier estado de error registrado previamente en el controlador base
        limpiarError();
        try {
            // Flujo operativo empleando Base de Datos (JDBC)
            if (jdbc) {
                boolean ok = asignaturaDAO.eliminarLogico(idAsignatura);
                auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_DELETE_LOGIC,
                        "Asignatura id=" + idAsignatura, ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Captura errores del motor de base de datos y los audita como fallidos
            setUltimoError(ex.getMessage());
            return false;
        }
        // Modificación del estado a inactivo en el entorno de memoria
        Asignatura existente = buscarPorId(idAsignatura);
        if (existente == null) {
            setUltimoError("Asignatura no encontrada.");
            return false;
        }
        // Aplica el cambio de estado (0 = inactivo) en vez de remover la instancia
        existente.setEstado(0);
        auditarCrud(PermisosRol.MOD_ASIGNATURAS, BitacoraController.ACCION_DELETE_LOGIC,
                "Asignatura id=" + idAsignatura, true);
        return true;
    }

    /**
     * Retorna el listado de todas las asignaturas activas dentro del sistema.
     *
     * @return Un objeto List conteniendo las asignaturas con estado habilitado (1).
     */
    public List<Asignatura> listarActivas() {
        try {
            // Flujo operativo empleando Base de Datos (JDBC)
            if (jdbc) {
                return asignaturaDAO.listarActivas();
            }
        } catch (SQLException ex) {
            // Devuelve una lista instanciada vacía para salvaguardar el flujo en la UI
            return new ArrayList<>();
        }
        // Genera una nueva lista filtrada a partir de los elementos cargados en memoria
        List<Asignatura> activas = new ArrayList<>();
        // Búsqueda lineal en la lista en memoria filtrando por estado activo (1)
        for (Asignatura a : asignaturas) {
            if (a.getEstado() == 1) {
                activas.add(a);
            }
        }
        return activas;
    }
}
