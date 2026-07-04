package com.horarios.util;

import com.horarios.model.Usuario;

/**
 * Permisos por rol para menú y operaciones CRUD (en memoria / UI).
 */
public final class PermisosRol {

    /** Identificador interno asociado al módulo de Panel de Inicio o Bienvenida. */
    public static final String MOD_INICIO = "INICIO";

    /** Identificador interno asociado a la gestión del personal docente. */
    public static final String MOD_DOCENTES = "DOCENTES";

    /** Identificador interno asociado al catálogo de asignaturas académicas. */
    public static final String MOD_ASIGNATURAS = "ASIGNATURAS";

    /** Identificador interno asociado al inventario de infraestructura y aulas físicas. */
    public static final String MOD_AULAS = "AULAS";

    /** Identificador interno asociado a la asignación y planeación de bloques de horarios. */
    public static final String MOD_HORARIOS = "HORARIOS";

    /** Identificador interno asociado al control de credenciales y cuentas de usuarios. */
    public static final String MOD_USUARIOS = "USUARIOS";

    /** Identificador interno asociado a la auditoría del sistema de trazas de operaciones. */
    public static final String MOD_BITACORA = "BITACORA";

    /** Identificador interno asociado a la pantalla de autogestión de perfil de cuenta. */
    public static final String MOD_PERFIL = "PERFIL";

    /**
     * Constructor privado para prevenir de forma estricta la instanciación de este componente utilitario.
     */
    private PermisosRol() {
    }

    /**
     * Dictamina si un usuario en sesión posee los privilegios suficientes para visualizar un módulo de la UI.
     * El módulo de Perfil es de libre acceso; ADMIN tiene omnipotencia; COORDINADOR visualiza todo excepto 
     * la administración de usuarios; y DOCENTE se encuentra restringido a Inicio y Horarios.
     *
     * @param u Entidad de usuario a auditar.
     * @param modulo Nombre identificador del módulo solicitado.
     * @return true si cumple con los criterios de visibilidad autorizados, false de lo contrario.
     */
    public static boolean puedeVerModulo(Usuario u, String modulo) {
        if (u == null || u.getRol() == null || modulo == null) {
            return false;
        }
        if (MOD_PERFIL.equals(modulo)) {
            return true;
        }
        String rol = u.getRol().trim().toUpperCase();
        if ("ADMIN".equals(rol)) {
            return true;
        }
        if ("COORDINADOR".equals(rol)) {
            return !MOD_USUARIOS.equals(modulo);
        }
        if ("DOCENTE".equals(rol)) {
            return MOD_INICIO.equals(modulo) || MOD_HORARIOS.equals(modulo);
        }
        return false;
    }

    /**
     * Dictamina si un usuario en sesión posee facultades de edición, alteración o borrado lógico sobre un módulo.
     * ADMIN retiene privilegios totales; COORDINADOR hereda sus permisos de vista pero se le restringe de 
     * forma explícita la alteración o purga de los registros de auditoría de la Bitácora; DOCENTE no posee permisos CRUD.
     *
     * @param u Entidad de usuario a auditar.
     * @param modulo Nombre identificador del módulo a transaccionar.
     * @return true si está facultado para orquestar cambios persistentes; false en caso denegado.
     */
    public static boolean puedeEditarModulo(Usuario u, String modulo) {
        if (u == null || u.getRol() == null || modulo == null) {
            return false;
        }
        String rol = u.getRol().trim().toUpperCase();
        if ("ADMIN".equals(rol)) {
            return true;
        }
        if ("COORDINADOR".equals(rol)) {
            return puedeVerModulo(u, modulo) && !MOD_BITACORA.equals(modulo);
        }
        return false;
    }

    /**
     * Método especializado de conveniencia para verificar ágilmente el acceso a los registros de bitácora.
     *
     * @param u Usuario en evaluación.
     * @return true si el perfil está autorizado para auditar las trazas del sistema.
     */
    public static boolean puedeVerBitacora(Usuario u) {
        return puedeVerModulo(u, MOD_BITACORA);
    }

    /** Exportación PDF/CSV de horarios y resumen (ADMIN y COORDINADOR). */
    public static boolean puedeExportarReportes(Usuario u) {
        return puedeEditarModulo(u, MOD_HORARIOS);
    }
}
