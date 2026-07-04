package com.horarios.controller;

import com.horarios.model.Docente;
import com.horarios.model.Usuario;
import com.horarios.model.dao.UsuarioDAO;
import com.horarios.util.ControladorBase;
import com.horarios.util.PasswordUtil;
import com.horarios.util.PermisosRol;
import com.horarios.util.PersistenciaConfig;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de negocio encargado de gestionar el ciclo de vida de los Usuarios.
 * Administra las políticas de seguridad de contraseñas, la inicialización de perfiles, 
 * y expone un motor de vinculación e integridad referencial bidireccional con el 
 * catálogo de Docentes, operando bajo un esquema de persistencia híbrido.
 * * @author 
 * @version 1.0
 */
public class UsuarioController extends ControladorBase {

    /** Colección indexada para el almacenamiento volátil de usuarios en memoria. */
    private final List<Usuario> usuarios;

    /** Secuenciador numérico incremental para asignar identificadores únicos en memoria. */
    private int secuenciaId;

    /** Objeto de acceso a datos (DAO) asignado para la persistencia relacional en la base de datos. */
    private final UsuarioDAO usuarioDAO;

    /** Bandera lógica que determina si la infraestructura de conexión JDBC está operativa. */
    private final boolean jdbc;

    /** Controlador auxiliar para gestionar la consistencia y estado de los Docentes vinculados. */
    private DocenteController docenteController;

    /** Bandera de control para suspender temporalmente las reglas de acoplamiento con Docentes. */
    private boolean omitirVinculo;

    public UsuarioController() {
        this.jdbc = PersistenciaConfig.isJdbcDisponible();
        this.usuarioDAO = jdbc ? new UsuarioDAO() : null;
        this.usuarios = jdbc ? null : new ArrayList<>();
        this.secuenciaId = 1;
        // Evalúa el tipo de persistencia activa para determinar la estrategia de inicialización
        if (!jdbc) {
            cargarAdminPorDefecto();
        } else {
            migrarClavesTextoPlano();
        }
    }

    /** Convierte contraseñas legadas en texto plano a hash SHA-256 + salt. */
    private void migrarClavesTextoPlano() {
        try {
            // Recorre de forma exhaustiva todos los usuarios registrados en el medio persistente
            for (Usuario u : usuarioDAO.listarTodos()) {
                // Valida si la contraseña actual no se encuentra bajo un formato de hash reconocido
                if (u.getPassword() != null && !PasswordUtil.esAlmacenadoHasheado(u.getPassword())) {
                    Usuario m = copiarUsuario(u);
                    // Aplica la función de derivación de claves para enmascarar el texto plano
                    m.setPassword(PasswordUtil.hashPassword(u.getPassword()));
                    usuarioDAO.actualizar(m);
                }
            }
        } catch (SQLException ex) {
            // Si falla la migración, el login seguirá rechazando texto plano tras el cambio de PasswordUtil.
        }
    }

    /**
     * Realiza una copia superficial de una instancia de Usuario para aislar mutaciones de estado.
     *
     * @param u Instancia original del objeto Usuario.
     * @return Nueva instancia clonada con los mismos atributos de datos.
     */
    private static Usuario copiarUsuario(Usuario u) {
        Usuario m = new Usuario();
        m.setIdUsuario(u.getIdUsuario());
        m.setUsername(u.getUsername());
        m.setPassword(u.getPassword());
        m.setRol(u.getRol());
        m.setCedula(u.getCedula());
        m.setNombres(u.getNombres());
        m.setApellidos(u.getApellidos());
        m.setEstado(u.getEstado());
        return m;
    }

    /**
     * Inyecta la referencia del controlador de docentes para habilitar las validaciones cruzadas.
     *
     * @param docenteController Instancia del controlador de docentes.
     */
    public void setDocenteController(DocenteController docenteController) {
        this.docenteController = docenteController;
    }

    /**
     * Registra un nuevo usuario suspendiendo de forma segura la ejecución de las 
     * reglas corporativas de vinculación con el catálogo de docentes.
     *
     * @param usuario Objeto Usuario a registrar.
     * @return El objeto Usuario registrado, o null si la operación es rechazada.
     */
    public Usuario registrarSinVinculo(Usuario usuario) {
        boolean prev = omitirVinculo;
        omitirVinculo = true;
        try {
            return registrar(usuario);
        } finally {
            // Restaura el estado previo de la bandera de control garantizando su ejecución
            omitirVinculo = prev;
        }
    }

    /**
     * Modifica los datos de un usuario existente suspendiendo de forma segura la 
     * ejecución de las reglas corporativas de vinculación con el catálogo de docentes.
     *
     * @param usuario Objeto Usuario con las modificaciones propuestas.
     * @return true si la actualización física concluyó satisfactoriamente; false en caso contrario.
     */
    public boolean actualizarSinVinculo(Usuario usuario) {
        boolean prev = omitirVinculo;
        omitirVinculo = true;
        try {
            return actualizar(usuario);
        } finally {
            // Restaura el estado previo de la bandera de control garantizando su ejecución
            omitirVinculo = prev;
        }
    }

    /**
     * Deshabilita de forma lógica a un usuario del sistema suspendiendo de forma segura 
     * la ejecución de las reglas corporativas de vinculación con el catálogo de docentes.
     *
     * @param idUsuario Identificador único del usuario a dar de baja.
     * @return true si la desactivación concluyó con éxito; false si el proceso se interrumpe.
     */
    public boolean eliminarLogicoSinVinculo(int idUsuario) {
        boolean prev = omitirVinculo;
        omitirVinculo = true;
        try {
            return eliminarLogico(idUsuario);
        } finally {
            // Restaura el estado previo de la bandera de control garantizando su ejecución
            omitirVinculo = prev;
        }
    }

    /**
     * Reactiva la cuenta de un usuario previamente inhabilitado asignándole el rol de 
     * DOCENTE y sincronizando sus campos de identidad con los datos actuales del catálogo.
     *
     * @param inactivo Instancia de control del usuario suspendido.
     * @param docente  Instancia de la entidad Docente con los datos de identidad actualizados.
     * @return true si la reactivación y actualización de perfil se consolidan; false si falla.
     */
    public boolean reactivarComoDocente(Usuario inactivo, Docente docente) {
        if (inactivo == null || docente == null) {
            return false;
        }
        try {
            // Invoca la instrucción de reactivación directa en el medio de almacenamiento persistente
            if (jdbc && !usuarioDAO.reactivar(inactivo.getIdUsuario())) {
                setUltimoError("No se pudo reactivar el usuario.");
                return false;
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            return false;
        }
        // Configura el clon con los datos del docente para homogeneizar las credenciales de acceso
        Usuario act = copiarUsuario(inactivo);
        act.setEstado(1);
        act.setRol("DOCENTE");
        act.setUsername(docente.getCedula());
        act.setCedula(docente.getCedula());
        act.setNombres(docente.getNombres());
        act.setApellidos(docente.getApellidos());
        return actualizarSinVinculo(act);
    }

    /**
     * Resuelve de forma deductiva el documento de identidad aplicable para el acoplamiento lógico, 
     * extrayéndolo del campo cédula o evaluando si el formato de su nombre de usuario es compatible.
     *
     * @param u Instancia del objeto Usuario bajo análisis.
     * @return Cadena con la cédula limpia y normalizada, o null si no se puede deducir.
     */
    private static String resolverCedulaVinculo(Usuario u) {
        if (u == null) {
            return null;
        }
        if (u.getCedula() != null && !u.getCedula().trim().isEmpty()) {
            return u.getCedula().trim();
        }
        // Evalúa de forma estricta si el nombre de usuario está compuesto por un patrón numérico de 8 dígitos
        if (u.getUsername() != null && u.getUsername().trim().matches("^\\d{8}$")) {
            return u.getUsername().trim();
        }
        return null;
    }

    /**
     * Determina mediante una comparación insensible a mayúsculas si el rol corresponde a un docente.
     *
     * @param rol Nombre del rol a evaluar.
     * @return true si el rol corresponde exactamente a la política de docentes; false en caso contrario.
     */
    private static boolean esRolDocente(String rol) {
        return rol != null && "DOCENTE".equalsIgnoreCase(rol.trim());
    }

    /**
     * Valida de manera estricta que no se intente dar de alta a un usuario con el rol 
     * DOCENTE directamente desde el panel o módulo de gestión de usuarios ordinarios.
     *
     * @param usuario Propuesta de datos del nuevo usuario.
     * @return true si la propuesta cumple con las directrices de alta; false si viola el flujo de negocio.
     */
    private boolean validarReglasVinculoAlta(Usuario usuario) {
        if (omitirVinculo) {
            return true;
        }
        if (esRolDocente(usuario.getRol())) {
            setUltimoError("El rol DOCENTE no se asigna desde Usuarios.\n\nUse el módulo Docentes.");
            return false;
        }
        return true;
    }

    /**
     * Evalúa la viabilidad técnica y académica de un cambio de rol o identidad en un usuario.
     * Impide despojar del rol DOCENTE a cuentas con planificaciones u horarios activos y 
     * restringe la asignación de este rol si el perfil no existe previamente en el catálogo de docentes.
     *
     * @param anterior Estado original del usuario en la fuente de datos.
     * @param nuevo    Estado modificado propuesto para el usuario.
     * @return true si los cambios propuestos son viables; false si se detecta un conflicto operativo.
     */
    private boolean validarReglasVinculoCambio(Usuario anterior, Usuario nuevo) {
        if (omitirVinculo || docenteController == null) {
            return true;
        }
        boolean eraDocente = esRolDocente(anterior.getRol());
        boolean esDocente = esRolDocente(nuevo.getRol());
        String cedAnterior = resolverCedulaVinculo(anterior);
        String cedNueva = resolverCedulaVinculo(nuevo);

        // Caso de uso 1: El usuario va a perder el privilegio y rol de Docente
        if (eraDocente && !esDocente) {
            if (cedAnterior != null) {
                Docente d = docenteController.buscarPorCedula(cedAnterior);
                // Verifica que no existan dependencias horarias activas asociadas al docente antes del cambio
                if (d != null && docenteController.tieneHorariosActivos(d.getIdDocente())) {
                    setUltimoError("No puede cambiar el rol: el docente tiene horarios activos asignados.");
                    return false;
                }
            }
            return true;
        }
        // Caso de uso 2: Intento explícito de escalar un perfil ordinario a Docente de forma directa
        if (!eraDocente && esDocente) {
            setUltimoError("El rol DOCENTE solo se asigna desde el módulo Docentes.");
            return false;
        }
        // Caso de uso 3: Se mantiene el rol pero el documento de identidad no figura activo en el catálogo
        if (esDocente && cedNueva != null && docenteController.buscarPorCedula(cedNueva) == null) {
            setUltimoError("El docente con cédula " + cedNueva + " no está activo en el catálogo.");
            return false;
        }
        return true;
    }

    /**
     * Aplica los efectos secundarios de la vinculación tras la persistencia exitosa de un cambio, 
     * provocando la baja automática en el catálogo de docentes si el usuario perdió dicho rol.
     *
     * @param anterior Estado inicial del usuario antes de la operación.
     * @param nuevo    Estado final consolidado del usuario.
     */
    private void aplicarVinculoTrasPersistir(Usuario anterior, Usuario nuevo) {
        if (omitirVinculo || docenteController == null || anterior == null || nuevo == null) {
            return;
        }
        boolean eraDocente = esRolDocente(anterior.getRol());
        boolean esDocente = esRolDocente(nuevo.getRol());
        String cedAnterior = resolverCedulaVinculo(anterior);
        // Desencadena la baja en cascada si la cuenta migra hacia otro grupo de permisos
        if (eraDocente && !esDocente && cedAnterior != null) {
            docenteController.bajaLogicaCatalogoPorCedula(cedAnterior);
        }
    }

    /**
     * Aplica la baja en cascada sobre el catálogo de docentes cuando el usuario matriz 
     * asociado es removido de forma lógica del sistema.
     *
     * @param eliminado Instancia del usuario que fue inhabilitado.
     */
    private void aplicarVinculoTrasEliminar(Usuario eliminado) {
        if (omitirVinculo || docenteController == null || eliminado == null) {
            return;
        }
        if (esRolDocente(eliminado.getRol())) {
            String ced = resolverCedulaVinculo(eliminado);
            if (ced != null) {
                docenteController.bajaLogicaCatalogoPorCedula(ced);
            }
        }
    }

    /**
     * Inicializa las credenciales maestras de administración por defecto para entornos 
     * volátiles en memoria sin persistencia relacional activa.
     */
    private void cargarAdminPorDefecto() {
        Usuario admin = new Usuario();
        admin.setIdUsuario(secuenciaId);
        secuenciaId++;
        admin.setUsername("admin");
        admin.setPassword(PasswordUtil.hashPassword("12345678"));
        admin.setRol("ADMIN");
        admin.setEstado(1);
        usuarios.add(admin);
    }

    /**
     * Da de alta a un usuario en el sistema tras aplicar las reglas de validación corporativas, 
     * previniendo la duplicidad de nombres de usuario y normalizando su contraseña.
     *
     * @param usuario Objeto Usuario con la propuesta de alta.
     * @return El objeto Usuario registrado e indexado, o null si la operación es rechazada.
     */
    public Usuario registrar(Usuario usuario) {
        limpiarError();
        // Evalúa que la procedencia del alta sea legal respecto a las políticas de roles
        if (!validarReglasVinculoAlta(usuario)) {
            auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_CREATE, getUltimoError(), false);
            return null;
        }
        if (usuario.getPassword() != null) {
            usuario.setPassword(PasswordUtil.normalizarParaAlmacenar(usuario.getPassword()));
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                if (usuarioDAO.buscarPorUsername(usuario.getUsername()) != null) {
                    setUltimoError("El username ya está registrado.");
                    auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_CREATE,
                            "Alta usuario rechazada: username duplicado.", false);
                    return null;
                }
                Usuario creado = usuarioDAO.insertar(usuario);
                auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_CREATE,
                        "Usuario creado: " + creado.getUsername(), true);
                return creado;
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_CREATE, ex.getMessage(), false);
            return null;
        }
        // Operación orientada a almacenamiento temporal en memoria
        if (buscarPorUsername(usuario.getUsername()) != null) {
            setUltimoError("El username ya está registrado.");
            return null;
        }
        usuario.setIdUsuario(secuenciaId++);
        usuario.setEstado(1);
        usuarios.add(usuario);
        auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_CREATE,
                "Usuario creado: " + usuario.getUsername(), true);
        return usuario;
    }

    /**
     * Actualiza las propiedades y credenciales de un usuario existente, resolviendo 
     * de forma automática la herencia de contraseñas y validando la exclusividad del identificador.
     *
     * @param usuarioActualizado Objeto Usuario modificado.
     * @return true si la actualización concluyó satisfactoriamente; false en caso contrario.
     */
    public boolean actualizar(Usuario usuarioActualizado) {
        limpiarError();
        Usuario existentePrevio = buscarPorId(usuarioActualizado.getIdUsuario());
        if (existentePrevio == null) {
            setUltimoError("Usuario no encontrado.");
            return false;
        }
        // Conserva de forma íntegra la contraseña previa si el campo actual se transmite vacío
        String pwdNueva = usuarioActualizado.getPassword();
        if (pwdNueva == null || pwdNueva.trim().isEmpty()) {
            usuarioActualizado.setPassword(existentePrevio.getPassword());
        } else {
            usuarioActualizado.setPassword(PasswordUtil.normalizarParaAlmacenar(pwdNueva.trim()));
        }
        // Valida la coherencia de la mutación de estado con respecto al módulo de docentes
        if (!validarReglasVinculoCambio(existentePrevio, usuarioActualizado)) {
            auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_UPDATE, getUltimoError(), false);
            return false;
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                Usuario otro = usuarioDAO.buscarPorUsername(usuarioActualizado.getUsername());
                // Previene choques de identidad garantizando la exclusividad del username
                if (otro != null && otro.getIdUsuario() != usuarioActualizado.getIdUsuario()) {
                    setUltimoError("El username ya pertenece a otro usuario.");
                    auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_UPDATE, "Username duplicado.", false);
                    return false;
                }
                boolean ok = usuarioDAO.actualizar(usuarioActualizado);
                auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_UPDATE,
                        "Usuario id=" + usuarioActualizado.getIdUsuario(), ok);
                if (!ok) {
                    setUltimoError("No se pudo actualizar el usuario.");
                } else {
                    aplicarVinculoTrasPersistir(existentePrevio, usuarioActualizado);
                }
                return ok;
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_UPDATE, ex.getMessage(), false);
            return false;
        }
        // Actualización de referencias de datos de forma local en memoria
        Usuario existente = existentePrevio;
        Usuario otro = buscarPorUsername(usuarioActualizado.getUsername());
        if (otro != null && otro.getIdUsuario() != existente.getIdUsuario()) {
            setUltimoError("El username ya pertenece a otro usuario.");
            return false;
        }
        existente.setUsername(usuarioActualizado.getUsername());
        existente.setPassword(usuarioActualizado.getPassword());
        existente.setRol(usuarioActualizado.getRol());
        existente.setCedula(usuarioActualizado.getCedula());
        existente.setNombres(usuarioActualizado.getNombres());
        existente.setApellidos(usuarioActualizado.getApellidos());
        aplicarVinculoTrasPersistir(existentePrevio, existente);
        auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_UPDATE,
                "Usuario id=" + existente.getIdUsuario(), true);
        return true;
    }

    /**
     * Recupera un objeto Usuario a partir de su clave primaria identificadora.
     *
     * @param idUsuario Clave única del usuario a buscar.
     * @return El objeto Usuario localizado y activo, o null si no se encuentra registrado.
     */
    public Usuario buscarPorId(int idUsuario) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return usuarioDAO.buscarPorId(idUsuario);
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            return null;
        }
        // Búsqueda secuencial selectiva sobre la colección volátil en memoria
        for (Usuario u : usuarios) {
            if (u.getIdUsuario() == idUsuario && u.getEstado() == 1) {
                return u;
            }
        }
        return null;
    }

    /**
     * Localiza un usuario activo en el sistema evaluando de forma insensible su username.
     *
     * @param username Nombre de usuario a consultar.
     * @return Objeto Usuario coincidente, o null si no figura activo en el catálogo.
     */
    public Usuario buscarPorUsername(String username) {
        if (username == null) {
            return null;
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return usuarioDAO.buscarPorUsername(username);
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            return null;
        }
        // Búsqueda secuencial selectiva sobre la colección volátil en memoria
        for (Usuario u : usuarios) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username) && u.getEstado() == 1) {
                return u;
            }
        }
        return null;
    }

    /**
     * Localiza un registro de usuario sin discriminar si su estado actual es activo o inactivo.
     * Useful para flujos de auditoría o procesos de reactivación de cuentas.
     *
     * @param username Nombre de usuario a consultar.
     * @return Objeto Usuario localizado, o null si no existe registro coincidente.
     */
    public Usuario buscarPorUsernameInclInactivo(String username) {
        if (username == null) {
            return null;
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return usuarioDAO.buscarPorUsernameInclInactivo(username);
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            return null;
        }
        // Búsqueda secuencial selectiva sobre la colección volátil en memoria
        for (Usuario u : usuarios) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Deshabilita lógicamente del sistema a un usuario configurando su estado en 0, 
     * propagando de forma colateral la baja al catálogo de docentes si corresponde.
     *
     * @param idUsuario Identificador único del usuario a dar de baja.
     * @return true si la baja concluyó con éxito; false si el proceso falla.
     */
    public boolean eliminarLogico(int idUsuario) {
        limpiarError();
        Usuario previo = buscarPorId(idUsuario);
        // Estrategia de rastreo exhaustivo en caso de que el elemento se encuentre pre-desactivado
        if (previo == null) {
            for (Usuario u : listarTodos()) {
                if (u.getIdUsuario() == idUsuario && u.getEstado() == 1) {
                    previo = u;
                    break;
                }
            }
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                boolean ok = usuarioDAO.eliminarLogico(idUsuario);
                if (ok && previo != null) {
                    aplicarVinculoTrasEliminar(previo);
                }
                auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_DELETE_LOGIC,
                        "Usuario id=" + idUsuario, ok);
                return ok;
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_DELETE_LOGIC, ex.getMessage(), false);
            return false;
        }
        // Ejecución de la baja lógica aplicada en memoria local
        Usuario existente = buscarPorIdMemoria(idUsuario);
        if (existente == null) {
            setUltimoError("Usuario no encontrado.");
            return false;
        }
        existente.setEstado(0);
        aplicarVinculoTrasEliminar(existente);
        auditarCrud(PermisosRol.MOD_USUARIOS, BitacoraController.ACCION_DELETE_LOGIC,
                "Usuario id=" + idUsuario, true);
        return true;
    }

    /**
     * Localiza una referencia de usuario en memoria sin discriminar restricciones de estado operativo.
     *
     * @param id Clave única del usuario.
     * @return Objeto Usuario localizado, o null si no se encuentra mapeado en el ArrayList.
     */
    private Usuario buscarPorIdMemoria(int id) {
        // Búsqueda secuencial selectiva sobre la colección volátil en memoria
        for (Usuario u : usuarios) {
            if (u.getIdUsuario() == id) {
                return u;
            }
        }
        return null;
    }

    /**
     * Recupera la totalidad de los usuarios del sistema cuyo estado operativo se encuentre activo (1).
     *
     * @return List estructurada conteniendo las instancias de Usuario activas.
     */
    public List<Usuario> listarActivos() {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return usuarioDAO.listarActivos();
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            return new ArrayList<>();
        }
        List<Usuario> activos = new ArrayList<>();
        // Búsqueda secuencial selectiva sobre la colección volátil en memoria
        for (Usuario u : usuarios) {
            if (u.getEstado() == 1) {
                activos.add(u);
            }
        }
        return activos;
    }

    /**
     * Obtiene el listado unificado de todos los usuarios registrados, ordenados por idUsuario.
     *
     * @return List con la totalidad de los usuarios históricos del sistema.
     */
    public List<Usuario> listarTodos() {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return usuarioDAO.listarTodos();
            }
        } catch (SQLException ex) {
            setUltimoError(ex.getMessage());
            return new ArrayList<>();
        }
        List<Usuario> todos = new ArrayList<>(usuarios);
        todos.sort(java.util.Comparator.comparingInt(Usuario::getIdUsuario));
        return todos;
    }

    /**
     * Contabiliza de forma directa la cantidad de usuarios activos en la plataforma.
     *
     * @return Valor entero con el número neto de usuarios habilitados.
     */
    public int contarActivos() {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return usuarioDAO.contarActivos();
            }
        } catch (SQLException ex) {
            return listarActivos().size();
        }
        return listarActivos().size();
    }

    /**
     * Actualiza el perfil del usuario en sesión (username, nombres, apellidos y opcionalmente clave).
     *
     * @return usuario actualizado o {@code null} si falló validación o persistencia
     */
    public Usuario actualizarPerfil(int idUsuario, String nuevoUsername, String nombres, String apellidos,
            String claveActual, String claveNueva, String claveConfirm) {
        limpiarError();
        Usuario existente = buscarPorId(idUsuario);
        if (existente == null) {
            setUltimoError("Usuario no encontrado.");
            return null;
        }
        String user = nuevoUsername != null ? nuevoUsername.trim() : "";
        if (user.isEmpty()) {
            setUltimoError("El username no puede estar vacío.");
            return null;
        }
        if (user.contains(" ")) {
            setUltimoError("El username no debe contener espacios.");
            return null;
        }
        String nom = nombres != null ? nombres.trim() : "";
        String ape = apellidos != null ? apellidos.trim() : "";
        // Validación de patrones alfabéticos nativos mediante expresiones regulares con soporte diacrítico
        if (!nom.isEmpty() && !nom.matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$")) {
            setUltimoError("Nombres inválidos: solo letras.");
            return null;
        }
        if (!ape.isEmpty() && !ape.matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$")) {
            setUltimoError("Apellidos inválidos: solo letras.");
            return null;
        }

        String passwordFinal = existente.getPassword();
        boolean cambiaClave = claveNueva != null && !claveNueva.trim().isEmpty();
        // Evalúa si el usuario ha solicitado explícitamente inicializar un cambio de contraseña
        if (cambiaClave) {
            String actual = claveActual != null ? claveActual.trim() : "";
            String nueva = claveNueva.trim();
            String confirm = claveConfirm != null ? claveConfirm.trim() : "";
            if (actual.isEmpty()) {
                setUltimoError("Debe ingresar su clave actual para cambiarla.");
                return null;
            }
            // Valida que la contraseña provista coincida con el hash resguardado en almacenamiento
            if (!PasswordUtil.verificar(actual, existente.getPassword())) {
                setUltimoError("La clave actual no es correcta.");
                auditarCrud(PermisosRol.MOD_PERFIL, BitacoraController.ACCION_UPDATE, "Cambio de clave fallido.", false);
                return null;
            }
            if (nueva.isEmpty()) {
                setUltimoError("La clave nueva no puede estar vacía.");
                return null;
            }
            if (!nueva.equals(confirm)) {
                setUltimoError("La confirmación de la clave nueva no coincide.");
                return null;
            }
            passwordFinal = PasswordUtil.normalizarParaAlmacenar(nueva);
        }

        // Construye un nuevo objeto de transferencia de datos con las modificaciones del perfil
        Usuario actualizado = new Usuario();
        actualizado.setIdUsuario(existente.getIdUsuario());
        actualizado.setUsername(user);
        actualizado.setPassword(passwordFinal);
        actualizado.setRol(existente.getRol());
        actualizado.setEstado(existente.getEstado());
        actualizado.setCedula(existente.getCedula());
        actualizado.setNombres(nom.isEmpty() ? existente.getNombres() : nom);
        actualizado.setApellidos(ape.isEmpty() ? existente.getApellidos() : ape);

        // Cláusula de salvaguarda de identidad obligatoria para usuarios pertenecientes al claustro docente
        if ("DOCENTE".equalsIgnoreCase(existente.getRol()) && existente.getCedula() != null
                && !existente.getCedula().equals(user)) {
            setUltimoError("Para rol DOCENTE el username debe coincidir con la cédula.");
            return null;
        }

        boolean ok = actualizar(actualizado);
        if (!ok) {
            auditarCrud(PermisosRol.MOD_PERFIL, BitacoraController.ACCION_UPDATE,
                    "Perfil id=" + idUsuario + " — " + getUltimoError(), false);
            return null;
        }
        auditarCrud(PermisosRol.MOD_PERFIL, BitacoraController.ACCION_UPDATE,
                "Perfil actualizado: " + user + (cambiaClave ? " (clave)" : ""), true);
        return buscarPorId(idUsuario);
    }
}
