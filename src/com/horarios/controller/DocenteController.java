package com.horarios.controller;

import com.horarios.model.Docente;
import com.horarios.model.Usuario;
import com.horarios.model.dao.DocenteDAO;
import com.horarios.util.ControladorBase;
import com.horarios.util.PasswordUtil;
import com.horarios.util.PermisosRol;
import com.horarios.util.PersistenciaConfig;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de negocio encargado de gestionar el ciclo de vida y las operaciones CRUD 
 * de la entidad Docente. Administra de forma integrada la persistencia híbrida (JDBC / Memoria) 
 * y sincroniza de manera automática los vínculos de acceso y roles con el controlador de usuarios.
 * * @author 
 * @version 1.0
 */
public class DocenteController extends ControladorBase {

    /** Colección indexada para retener de forma volátil los docentes si JDBC no está activo. */
    private final List<Docente> docentes;

    /** Contador secuencial para la asignación de IDs únicos autoincrementales en memoria. */
    private int secuenciaId;

    /** Controlador auxiliar de usuarios para coordinar y sincronizar las cuentas de acceso. */
    private final UsuarioController usuarioController;

    /** Objeto de acceso a datos para la persistencia permanente en la base de datos. */
    private final DocenteDAO docenteDAO;

    /** Bandera que define si la comunicación e infraestructura JDBC está habilitada. */
    private final boolean jdbc;

    /** Controlador auxiliar encargado de evaluar dependencias con la asignación de horarios. */
    private HorarioController horarioController;

    /**
     * Constructor por defecto. Inicializa una instancia del controlador sin enlazar 
     * un controlador de usuarios dependiente.
     */
    public DocenteController() {
        this(null);
    }

    /**
     * Constructor por defecto. Inicializa una instancia del controlador sin enlazar 
     * un controlador de usuarios dependiente.
     */
    public DocenteController(UsuarioController usuarioController) {
        this.jdbc = PersistenciaConfig.isJdbcDisponible();
        this.docenteDAO = jdbc ? new DocenteDAO() : null;
        this.docentes = jdbc ? null : new ArrayList<>();
        this.secuenciaId = 1;
        this.usuarioController = usuarioController;
    }

    /**
     * Inyecta la dependencia necesaria del controlador de horarios.
     *
     * @param horarioController Instancia del controlador de horarios.
     */
    public void setHorarioController(HorarioController horarioController) {
        this.horarioController = horarioController;
    }

    /**
     * Corrige datos huérfanos: docente activo sin usuario DOCENTE activo vinculado.
     */
    public void reconciliarVinculos() {
        // Valida la existencia del controlador antes de iniciar la conciliación
        if (usuarioController == null) {
            return;
        }
        // Recorre la lista de docentes activos buscando registros desvinculados
        for (Docente d : listarActivos()) {
            if (!esDocenteVinculadoActivo(d)) {
                // Aplica la baja en el catálogo si no cuenta con su respectivo usuario activo
                bajaLogicaCatalogo(d.getIdDocente());
            }
        }
    }

    /**
     * Registra un nuevo docente, controlando duplicidades de cédula y creando de forma 
     * automática su respectivo usuario de acceso con rol DOCENTE.
     *
     * @param docente Objeto con los datos del docente a ingresar.
     * @return El objeto Docente registrado formalmente, o null si la operación es rechazada.
     */
    public Docente registrar(Docente docente) {
        // Limpia el registro de errores heredado
        limpiarError();
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                // Validación para evitar duplicidad de cédula en la BD
                if (docenteDAO.buscarPorCedula(docente.getCedula()) != null) {
                    setUltimoError("La cédula ya está registrada.");
                    auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_CREATE, "Cédula duplicada.", false);
                    return null;
                }
                // Inserción inicial del docente en la base de datos
                Docente creado = docenteDAO.insertar(docente);
                // Intenta crear o actualizar el usuario de acceso vinculado
                if (!vincularUsuarioDocente(creado)) {
                    try {
                        // Rollback manual: elimina lógicamente al docente si falla la cuenta de acceso
                        docenteDAO.eliminarLogico(creado.getIdDocente());
                    } catch (SQLException exRollback) {
                        setUltimoError("No se pudo crear la cuenta del docente y falló la reversión del registro.");
                        return null;
                    }
                    // Captura e informa la razón específica del fallo en el controlador de usuarios
                    String errUsuario = usuarioController != null ? usuarioController.getUltimoError() : null;
                    setUltimoError(errUsuario != null ? errUsuario
                            : "No se pudo crear la cuenta de acceso del docente.");
                // Auditoría de registro completado con éxito en JDBC
                    auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_CREATE,
                            getUltimoError(), false);
                    return null;
                }
                // Auditoría de registro completado con éxito en JDBC
                auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_CREATE,
                        "Docente cédula=" + creado.getCedula(), true);
                return creado;
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_CREATE, ex.getMessage(), false);
            return null;
        }
        // Flujo operativo alternativo en memoria (List)
        if (buscarPorCedula(docente.getCedula()) != null) {
            setUltimoError("La cédula ya está registrada.");
            return null;
        }
        // Asignación manual de atributos de control e inserción local
        docente.setIdDocente(secuenciaId++);
        docente.setEstado(1);
        docentes.add(docente);
        // Vinculación del usuario en entorno local
        if (!vincularUsuarioDocente(docente)) {
            // Remueve al docente de la memoria si el enlace falla
            docentes.remove(docente);
            return null;
        }
                // Auditoría de registro completado con éxito en JDBC
        auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_CREATE,
                "Docente cédula=" + docente.getCedula(), true);
        return docente;
    }

    /**
     * Automatiza la vinculación, reconfiguración o registro inicial del usuario de acceso 
     * asociado al docente utilizando la cédula como credencial primaria.
     *
     * @param docente Instancia del docente a vincular.
     * @return true si el enlace del usuario fue exitoso; false en caso contrario.
     */
    private boolean vincularUsuarioDocente(Docente docente) {
        // Retorna con éxito por defecto si no hay dependencias obligatorias configuradas
        if (usuarioController == null || docente == null) {
            return true;
        }
        String cedula = docente.getCedula();
        Usuario activo = usuarioController.buscarPorUsername(cedula);
        // Escenario 1: El usuario existe y está activo; actualiza datos y fuerza rol DOCENTE
        if (activo != null) {
            Usuario act = copiarUsuario(activo);
            act.setRol("DOCENTE");
            act.setCedula(cedula);
            act.setNombres(docente.getNombres());
            act.setApellidos(docente.getApellidos());
            return usuarioController.actualizarSinVinculo(act);
        }
        Usuario inactivo = usuarioController.buscarPorUsernameInclInactivo(cedula);
        // Escenario 2: El usuario existe inactivo; ejecuta una reactivación selectiva
        if (inactivo != null) {
            return usuarioController.reactivarComoDocente(inactivo, docente);
        }
        // Escenario 3: El usuario no existe; crea credenciales e inicializa el registro
        Usuario u = new Usuario();
        u.setUsername(cedula);
        u.setPassword(PasswordUtil.hashPassword(cedula));
        u.setRol("DOCENTE");
        u.setEstado(1);
        u.setCedula(cedula);
        u.setNombres(docente.getNombres());
        u.setApellidos(docente.getApellidos());
        return usuarioController.registrarSinVinculo(u) != null;
    }

    /**
     * Duplica de forma exacta los valores de un objeto Usuario para evitar efectos secundarios de referencias.
     *
     * @param u Objeto Usuario de origen.
     * @return Una nueva instancia idéntica de Usuario.
     */
    private static Usuario copiarUsuario(Usuario u) {
        Usuario c = new Usuario();
        c.setIdUsuario(u.getIdUsuario());
        c.setUsername(u.getUsername());
        c.setPassword(u.getPassword());
        c.setRol(u.getRol());
        c.setCedula(u.getCedula());
        c.setNombres(u.getNombres());
        c.setApellidos(u.getApellidos());
        c.setEstado(u.getEstado());
        return c;
    }

    /**
     * Actualiza la información del docente y propaga los cambios en los atributos 
     * personales al usuario de acceso correspondiente.
     *
     * @param docenteActualizado Objeto con los datos nuevos.
     * @return true si se aplicó con éxito; false en caso de error o restricción.
     */
    public boolean actualizar(Docente docenteActualizado) {
        // Limpia el registro de errores heredado
        limpiarError();
        Docente existente = buscarPorId(docenteActualizado.getIdDocente());
        // Valida existencia del registro en estado activo
        if (existente == null || existente.getEstado() != 1) {
            setUltimoError("Docente no encontrado o inactivo.");
            return false;
        }
        // Regla de Negocio estricta: Bloquea la alteración de la cédula del docente
        if (docenteActualizado.getCedula() != null && existente.getCedula() != null
                && !existente.getCedula().equals(docenteActualizado.getCedula().trim())) {
            setUltimoError("No se puede cambiar la cédula del docente.\n\nRegistre uno nuevo y elimine este si corresponde.");
            return false;
        }
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                boolean ok = docenteDAO.actualizar(docenteActualizado);
                if (ok) {
                    // Mantiene la consistencia de datos personales en la tabla de Usuarios
                    sincronizarUsuarioDesdeDocente(docenteActualizado);
                }
        // Auditoría del proceso local
                auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_UPDATE,
                        "Docente id=" + docenteActualizado.getIdDocente(), ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_UPDATE, ex.getMessage(), false);
            return false;
        }
        // Flujo de actualización física local en memoria (List)
        existente.setNombres(docenteActualizado.getNombres());
        existente.setApellidos(docenteActualizado.getApellidos());
        existente.setCorreo(docenteActualizado.getCorreo());
        existente.setTelefono(docenteActualizado.getTelefono());
        sincronizarUsuarioDesdeDocente(existente);
        // Auditoría del proceso local
        auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_UPDATE,
                "Docente id=" + existente.getIdDocente(), true);
        return true;
    }

    /**
     * Sincroniza los nombres y apellidos en el módulo de usuarios a partir de las modificaciones del docente.
     *
     * @param docente Objeto docente actualizado.
     */
    private void sincronizarUsuarioDesdeDocente(Docente docente) {
        if (usuarioController == null || docente == null || docente.getCedula() == null) {
            return;
        }
        Usuario u = usuarioController.buscarPorUsername(docente.getCedula());
        // Filtra para asegurar que sólo afecte a usuarios con rol DOCENTE activo
        if (u == null || !"DOCENTE".equalsIgnoreCase(u.getRol())) {
            return;
        }
        Usuario act = copiarUsuario(u);
        act.setNombres(docente.getNombres());
        act.setApellidos(docente.getApellidos());
        act.setCedula(docente.getCedula());
        usuarioController.actualizarSinVinculo(act);
    }

    /**
     * Recupera un docente basándose en su identificador único primario.
     *
     * @param idDocente Identificador numérico del docente.
     * @return El objeto Docente asociado o null si está inactivo/inexistente.
     */
    public Docente buscarPorId(int idDocente) {
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                return docenteDAO.buscarPorId(idDocente);
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            return null;
        }
        // Búsqueda secuencial en la lista en memoria
        for (Docente d : docentes) {
            if (d.getIdDocente() == idDocente && d.getEstado() == 1) {
                return d;
            }
        }
        return null;
    }

    /**
     * Busca un docente activo a partir de su número de cédula.
     *
     * @param cedula Cédula del docente a consultar.
     * @return El objeto Docente activo coincidente, o null si no se localiza.
     */
    public Docente buscarPorCedula(String cedula) {
        if (cedula == null) {
            return null;
        }
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                return docenteDAO.buscarPorCedula(cedula);
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            return null;
        }
        // Búsqueda secuencial en la lista en memoria
        for (Docente d : docentes) {
            if (d.getCedula() != null && d.getCedula().equals(cedula) && d.getEstado() == 1) {
                return d;
            }
        }
        return null;
    }

    /**
     * Busca un docente en la colección sin importar si su estado actual es activo o inactivo.
     *
     * @param cedula Cédula del docente.
     * @return El objeto Docente localizado o null.
     */
    public Docente buscarPorCedulaInclInactivo(String cedula) {
        if (cedula == null) {
            return null;
        }
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                return docenteDAO.buscarPorCedulaInclInactivo(cedula);
            }
        } catch (SQLException ex) {
            return null;
        }
        // Búsqueda secuencial en la lista en memoria
        for (Docente d : docentes) {
            if (d.getCedula() != null && d.getCedula().equals(cedula)) {
                return d;
            }
        }
        return null;
    }

    /** Docentes activos cuyo usuario vinculado sigue con rol DOCENTE (para horarios). */
    public List<Docente> listarActivosParaHorarios() {
        List<Docente> activos = listarActivos();
        // Valida la existencia del controlador antes de iniciar la conciliación
        if (usuarioController == null) {
            return activos;
        }
        List<Docente> filtrados = new ArrayList<>();
        for (Docente d : activos) {
            if (esDocenteVinculadoActivo(d)) {
                filtrados.add(d);
            }
        }
        return filtrados;
    }

    /**
     * Verifica que el docente posea un usuario en estado activo y configurado con rol DOCENTE.
     *
     * @param d El docente a comprobar.
     * @return true si cumple las condiciones de seguridad; false en caso contrario.
     */
    private boolean esDocenteVinculadoActivo(Docente d) {
        if (d == null || d.getCedula() == null || usuarioController == null) {
            return false;
        }
        Usuario u = usuarioController.buscarPorUsername(d.getCedula());
        return u != null && u.getEstado() == 1 && "DOCENTE".equalsIgnoreCase(u.getRol());
    }

    /**
     * Baja lógica solo en catálogo docentes (sin tocar usuario). Usado al cambiar rol en Usuarios.
     */
    public boolean bajaLogicaCatalogo(int idDocente) {
        // Limpia el registro de errores heredado
        limpiarError();
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                return docenteDAO.eliminarLogico(idDocente);
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            return false;
        }
        // Búsqueda secuencial en la lista en memoria
        for (Docente d : docentes) {
            if (d.getIdDocente() == idDocente) {
                d.setEstado(0);
                return true;
            }
        }
        return false;
    }

    /**
     * Localiza y ejecuta la baja lógica exclusiva del catálogo por medio del número de cédula.
     *
     * @param cedula Cédula del docente.
     * @return true al finalizar con éxito o si el docente no existía de antemano.
     */
    public boolean bajaLogicaCatalogoPorCedula(String cedula) {
        Docente d = buscarPorCedula(cedula);
        if (d == null) {
            return true;
        }
        return bajaLogicaCatalogo(d.getIdDocente());
    }

    /**
     * Evalúa si el docente seleccionado cuenta con horarios activos en el sistema a través del HorarioController.
     *
     * @param idDocente Identificador numérico del docente.
     * @return true si posee al menos un horario activo; false si no tiene o no está enlazado el controlador.
     */
    public boolean tieneHorariosActivos(int idDocente) {
        if (horarioController == null || idDocente <= 0) {
            return false;
        }
        return horarioController.contarHorariosActivosPorDocente(idDocente) > 0;
    }

    /**
     * Ejecuta una baja lógica completa en cascada: deshabilita al docente y procede 
     * a dar de baja a su cuenta de usuario vinculada.
     *
     * @param idDocente Identificador numérico del docente.
     * @return true si el proceso en cascada concluye con éxito; false si ocurre un error.
     */
    public boolean eliminarLogico(int idDocente) {
        // Limpia el registro de errores heredado
        limpiarError();
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                Docente d = docenteDAO.buscarPorId(idDocente);
                boolean ok = docenteDAO.eliminarLogico(idDocente);
                if (ok && d != null && usuarioController != null) {
                    Usuario u = usuarioController.buscarPorUsername(d.getCedula());
                    if (u != null) {
                        // Deshabilita de forma aislada la cuenta de usuario vinculada
                        usuarioController.eliminarLogicoSinVinculo(u.getIdUsuario());
                    }
                }
        // Registro de auditoría del proceso local en cascada
                auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_DELETE_LOGIC,
                        "Docente id=" + idDocente, ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_DELETE_LOGIC, ex.getMessage(), false);
            return false;
        }
        // Flujo en cascada operando en memoria (List)
        Docente existente = buscarPorId(idDocente);
        if (existente == null) {
            setUltimoError("Docente no encontrado.");
            return false;
        }
        existente.setEstado(0);
        if (usuarioController != null && existente.getCedula() != null) {
            Usuario u = usuarioController.buscarPorUsername(existente.getCedula());
            if (u != null) {
                        // Deshabilita de forma aislada la cuenta de usuario vinculada
                usuarioController.eliminarLogicoSinVinculo(u.getIdUsuario());
            }
        }
        // Registro de auditoría del proceso local en cascada
        auditarCrud(PermisosRol.MOD_DOCENTES, BitacoraController.ACCION_DELETE_LOGIC,
                "Docente id=" + idDocente, true);
        return true;
    }

    /**
     * Extrae todos los docentes cargados cuyo estado de control sea activo (1).
     *
     * @return Un listado (List) estructurado con docentes activos.
     */
    public List<Docente> listarActivos() {
        try {
            // Flujo de persistencia interactuando con Base de Datos (JDBC)
            if (jdbc) {
                return docenteDAO.listarActivos();
            }
        } catch (SQLException ex) {
            // Manejo y registro de excepciones SQL directas
            setUltimoError(ex.getMessage());
            return new ArrayList<>();
        }
        List<Docente> activos = new ArrayList<>();
        // Búsqueda secuencial en la lista en memoria
        for (Docente d : docentes) {
            if (d.getEstado() == 1) {
                activos.add(d);
            }
        }
        return activos;
    }
}
