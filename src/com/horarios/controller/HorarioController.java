package com.horarios.controller;

import com.horarios.model.Asignatura;
import com.horarios.model.Aula;
import com.horarios.model.Docente;
import com.horarios.model.Horario;
import com.horarios.model.dao.HorarioDAO;
import com.horarios.util.ControladorBase;
import com.horarios.util.PermisosRol;
import com.horarios.util.PersistenciaConfig;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reglas de negocio y motor de detección de colisiones.
 * Antes de persistir se valida integridad referencial y choques docente/aula/límite semanal por asignatura.
 */
public class HorarioController extends ControladorBase {

    /** Colección indexada para el almacenamiento volátil de horarios en memoria. */
    private final List<Horario> horarios;

    /** Secuenciador numérico incremental para asignar identificadores únicos en memoria. */
    private int secuenciaId;

    /** Controlador auxiliar para la validación de integridad y estado de los Docentes. */
    private final DocenteController docenteController;

    /** Controlador auxiliar para la validación de integridad y límites de las Asignaturas. */
    private final AsignaturaController asignaturaController;

    /** Controlador auxiliar para la validación de disponibilidad y estado de las Aulas. */
    private final AulaController aulaController;

    /** Objeto de acceso a datos (DAO) asignado para la persistencia relacional en la base de datos. */
    private final HorarioDAO horarioDAO;

    /** Bandera lógica que determina si la infraestructura de conexión JDBC está operativa. */
    private final boolean jdbc;

    /**
     * Constructor por defecto. Inicializa el controlador sin inyectar dependencias 
     * externas de catálogos.
     */
    public HorarioController() {
        this(null, null, null);
    }

    public HorarioController(DocenteController docenteController,
            AsignaturaController asignaturaController,
            AulaController aulaController) {
        this.jdbc = PersistenciaConfig.isJdbcDisponible();
        this.horarioDAO = jdbc ? new HorarioDAO() : null;
        this.horarios = jdbc ? null : new ArrayList<>();
        this.secuenciaId = 1;
        this.docenteController = docenteController;
        this.asignaturaController = asignaturaController;
        this.aulaController = aulaController;
    }

    /**
     * Obtiene el mensaje del último error capturado durante los procesos de validación.
     *
     * @return Cadena de texto con la descripción del error, o null si no hay registros.
     */
    public String getUltimoErrorValidacion() {
        return ultimoError != null ? ultimoError : null;
    }

    /**
     * Define de forma interna el mensaje descriptivo del error de validación detectado.
     *
     * @param mensaje Texto del mensaje de error.
     */
    private void setUltimoErrorValidacion(String mensaje) {
        this.ultimoError = mensaje;
    }

    /**
     * @param excluirIdHorario id a ignorar (actualización); null en altas.
     * @return null si OK; mensaje descriptivo si rechazado.
     */
    public String validarHorario(Horario candidato, Integer excluirIdHorario) {
        // Limpia cualquier estado de error anterior en la jerarquía del objeto
        limpiarError();
        // Validaciones iniciales de integridad de la estructura de datos candidata
        if (candidato == null) {
            return "Datos de horario inválidos.";
        }
        if (candidato.getHoraInicio() == null || candidato.getHoraFin() == null) {
            return "Debe indicar hora de inicio y fin.";
        }
        // Verifica que la delimitación temporal del rango de horas sea coherente
        if (!candidato.getHoraInicio().before(candidato.getHoraFin())) {
            return "La hora de inicio debe ser menor que la hora fin.";
        }
        String dia = normalizarDia(candidato.getDiaSemana());
        if (dia == null) {
            return "Día de la semana inválido. Use LUNES..DOMINGO.";
        }

        // Verifica la existencia y disponibilidad operativa del docente enlazado
        if (docenteController != null) {
            Docente d = docenteController.buscarPorId(candidato.getIdDocente());
            if (d == null || d.getEstado() != 1) {
                return "El docente indicado no existe o está inactivo.";
            }
        }
        // Verifica la existencia y disponibilidad operativa de la asignatura seleccionada
        if (asignaturaController != null) {
            Asignatura a = asignaturaController.buscarPorId(candidato.getIdAsignatura());
            if (a == null || a.getEstado() != 1) {
                return "La asignatura indicada no existe o está inactiva.";
            }
        }
        // Verifica la existencia y disponibilidad operativa del espacio físico o aula
        if (aulaController != null) {
            Aula au = aulaController.buscarPorId(candidato.getIdAula());
            if (au == null || au.getEstado() != 1) {
                return "El aula indicada no existe o está inactiva.";
            }
        }

        // Motor de detección de conflictos por solapamiento de agendas en registros activos
        for (Horario otro : listarActivos()) {
            if (otro.getEstado() != 1) {
                continue;
            }
            // Omite el análisis si coincide con el identificador en proceso de actualización
            if (excluirIdHorario != null && otro.getIdHorario() == excluirIdHorario) {
                continue;
            }
            String otroDia = normalizarDia(otro.getDiaSemana());
            if (otroDia == null || !dia.equals(otroDia)) {
                continue;
            }
            // Condición de colisión 1: El docente asignado ya tiene otra sesión en ese intervalo
            if (otro.getIdDocente() == candidato.getIdDocente()
                    && solapan(candidato.getHoraInicio(), candidato.getHoraFin(), otro.getHoraInicio(), otro.getHoraFin())) {
                return "Conflicto de horario: el docente ya tiene otra clase solapada ese día.";
            }
            // Condición de colisión 2: El espacio físico / aula ya se encuentra ocupado en ese intervalo
            if (otro.getIdAula() == candidato.getIdAula()
                    && solapan(candidato.getHoraInicio(), candidato.getHoraFin(), otro.getHoraInicio(), otro.getHoraFin())) {
                return "Conflicto de horario: el aula ya está ocupada en ese intervalo.";
            }
        }

        // Verifica la existencia y disponibilidad operativa de la asignatura seleccionada
        if (asignaturaController != null) {
            Asignatura asig = asignaturaController.buscarPorId(candidato.getIdAsignatura());
            if (asig != null) {
                double horasActuales = sumarHorasSemanaAsignatura(candidato.getIdAsignatura(), excluirIdHorario);
                double horasCandidato = duracionHoras(candidato.getHoraInicio(), candidato.getHoraFin());
                // Aplica un margen de tolerancia épsilon (1e-6) para mitigar imprecisiones de coma flotante
                if (horasActuales + horasCandidato > asig.getHorasSemanales() + 1e-6) {
                    return "Conflicto de asignatura: se supera el límite de horas semanales (" + asig.getHorasSemanales() + " h).";
                }
            }
        }

        return null;
    }

    /** Compatibilidad con vista existente: true = válido. */
    public boolean validarChoques(Horario horario) {
        String err = validarHorario(horario, null);
        // Si el motor detecta una colisión, cancela y audita el evento fallido
        if (err != null) {
            setUltimoErrorValidacion(err);
            return false;
        }
        return true;
    }

    /**
     * Valida la existencia de choques de agenda para procesos de actualización, 
     * omitiendo el registro original de la validación cruzada.
     *
     * @param horario           Objeto Horario modificado.
     * @param idHorarioExcluir Identificador del registro original.
     * @return true si la actualización es viable y libre de colisiones; false si genera conflictos.
     */
    public boolean validarChoquesActualizacion(Horario horario, int idHorarioExcluir) {
        String err = validarHorario(horario, idHorarioExcluir);
        // Si el motor detecta una colisión, cancela y audita el evento fallido
        if (err != null) {
            setUltimoErrorValidacion(err);
            return false;
        }
        return true;
    }

    /**
     * Inserta un nuevo horario en el sistema tras validar y garantizar la ausencia 
     * absoluta de conflictos académicos o físicos.
     *
     * @param horario Instancia del objeto Horario a dar de alta.
     * @return El objeto Horario registrado con sus propiedades de control asignadas, 
     * o null si se cancela la operación.
     */
    public Horario registrar(Horario horario) {
        String err = validarHorario(horario, null);
        // Si el motor detecta una colisión, cancela y audita el evento fallido
        if (err != null) {
            setUltimoErrorValidacion(err);
            auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_CREATE, err, false);
            return null;
        }
        horario.setDiaSemana(normalizarDia(horario.getDiaSemana()));
        if (horario.getFechaRegistro() == null) {
            horario.setFechaRegistro(new Timestamp(System.currentTimeMillis()));
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                Horario c = horarioDAO.insertar(horario);
        // Limpia cualquier estado de error anterior en la jerarquía del objeto
                limpiarError();
                auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_CREATE,
                        "Horario id=" + c.getIdHorario(), true);
                return c;
            }
        } catch (SQLException ex) {
            // Registra el error SQL y reporta el fallo en la auditoría del sistema
            setUltimoErrorValidacion(ex.getMessage());
            auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_CREATE, ex.getMessage(), false);
            return null;
        }
        // Operación orientada a almacenamiento temporal en memoria
        horario.setIdHorario(secuenciaId++);
        horario.setEstado(1);
        horarios.add(horario);
        // Limpia cualquier estado de error anterior en la jerarquía del objeto
        limpiarError();
        auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_CREATE,
                "Horario id=" + horario.getIdHorario(), true);
        return horario;
    }

    /**
     * Modifica los parámetros de un horario activo existente evaluando previamente 
     * que los nuevos cambios introducidos no generen colisiones de agenda.
     *
     * @param horarioActualizado Objeto Horario estructurado con las nuevas modificaciones.
     * @return true si la actualización física concluyó satisfactoriamente; false en caso contrario.
     */
    public boolean actualizar(Horario horarioActualizado) {
        Horario existente = buscarPorId(horarioActualizado.getIdHorario());
        // Verifica que el registro a alterar exista previamente y esté en estado activo
        if (existente == null || existente.getEstado() != 1) {
            setUltimoErrorValidacion("Horario no encontrado o inactivo.");
            return false;
        }
        // Ejecuta la validación del motor de colisiones excluyendo el ID bajo edición
        String err = validarHorario(horarioActualizado, horarioActualizado.getIdHorario());
        // Si el motor detecta una colisión, cancela y audita el evento fallido
        if (err != null) {
            setUltimoErrorValidacion(err);
            auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_UPDATE, err, false);
            return false;
        }
        horarioActualizado.setDiaSemana(normalizarDia(horarioActualizado.getDiaSemana()));
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                boolean ok = horarioDAO.actualizar(horarioActualizado);
                auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_UPDATE,
                        "Horario id=" + horarioActualizado.getIdHorario(), ok);
        // Limpia cualquier estado de error anterior en la jerarquía del objeto
                limpiarError();
                return ok;
            }
        } catch (SQLException ex) {
            // Registra el error SQL y reporta el fallo en la auditoría del sistema
            setUltimoErrorValidacion(ex.getMessage());
            return false;
        }
        // Actualización de referencias de datos de forma local en memoria
        existente.setIdDocente(horarioActualizado.getIdDocente());
        existente.setIdAsignatura(horarioActualizado.getIdAsignatura());
        existente.setIdAula(horarioActualizado.getIdAula());
        existente.setDiaSemana(horarioActualizado.getDiaSemana());
        existente.setHoraInicio(horarioActualizado.getHoraInicio());
        existente.setHoraFin(horarioActualizado.getHoraFin());
        // Limpia cualquier estado de error anterior en la jerarquía del objeto
        limpiarError();
        auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_UPDATE,
                "Horario id=" + existente.getIdHorario(), true);
        return true;
    }

    /**
     * Recupera un objeto Horario a partir de su clave primaria identificadora.
     *
     * @param idHorario Clave única del horario a buscar.
     * @return El objeto Horario localizado, o null si no se encuentra registrado.
     */
    public Horario buscarPorId(int idHorario) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.buscarPorId(idHorario);
            }
        } catch (SQLException ex) {
            // Registra el error SQL y reporta el fallo en la auditoría del sistema
            setUltimoErrorValidacion(ex.getMessage());
            return null;
        }
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getIdHorario() == idHorario) {
                return h;
            }
        }
        return null;
    }

    /**
     * Realiza el borrado lógico (deshabilitación) de un horario del sistema cambiando su estado a 0.
     *
     * @param idHorario Identificador del registro a deshabilitar.
     * @return true si la desactivación del elemento concluyó con éxito; false si falla.
     */
    public boolean eliminarLogico(int idHorario) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                boolean ok = horarioDAO.eliminarLogico(idHorario);
                auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_DELETE_LOGIC,
                        "Horario id=" + idHorario, ok);
                return ok;
            }
        } catch (SQLException ex) {
            // Registra el error SQL y reporta el fallo en la auditoría del sistema
            setUltimoErrorValidacion(ex.getMessage());
            return false;
        }
        Horario existente = buscarPorId(idHorario);
        if (existente == null) {
            return false;
        }
        // Modificación del estado para aplicar la baja lógica en memoria
        existente.setEstado(0);
        auditarCrud(PermisosRol.MOD_HORARIOS, BitacoraController.ACCION_DELETE_LOGIC,
                "Horario id=" + idHorario, true);
        return true;
    }

    /**
     * Recupera la totalidad de los horarios del sistema cuyo estado se encuentre activo (1).
     *
     * @return List estructurada conteniendo las instancias de Horario activas.
     */
    public List<Horario> listarActivos() {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.listarActivos();
            }
        } catch (SQLException ex) {
            return new ArrayList<>();
        }
        List<Horario> activos = new ArrayList<>();
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getEstado() == 1) {
                activos.add(h);
            }
        }
        return activos;
    }

    /**
     * Obtiene el listado de horarios activos vinculados de forma exclusiva a un docente determinado.
     *
     * @param idDocente Clave primaria del docente.
     * @return List con los horarios asociados al docente.
     */
    public List<Horario> listarActivosPorDocente(int idDocente) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.listarActivosPorDocente(idDocente);
            }
        } catch (SQLException ex) {
            return new ArrayList<>();
        }
        List<Horario> r = new ArrayList<>();
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getEstado() == 1 && h.getIdDocente() == idDocente) {
                r.add(h);
            }
        }
        return r;
    }

    /**
     * Contabiliza de forma ágil la cantidad neta de clases o bloques asignados a un docente específico.
     *
     * @param idDocente Identificador primario del docente.
     * @return Cantidad entera representativa de los horarios activos del docente.
     */
    public int contarHorariosActivosPorDocente(int idDocente) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.contarActivosPorDocente(idDocente);
            }
        } catch (SQLException ex) {
            return listarActivosPorDocente(idDocente).size();
        }
        int n = 0;
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getEstado() == 1 && h.getIdDocente() == idDocente) {
                n++;
            }
        }
        return n;
    }

    /**
     * Recupera todas las planificaciones horarias activas asignadas a una materia o asignatura particular.
     *
     * @param idAsignatura Clave primaria de la asignatura.
     * @return List con las coincidencias de horarios activos localizados.
     */
    public List<Horario> listarActivosPorAsignatura(int idAsignatura) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.listarActivosPorAsignatura(idAsignatura);
            }
        } catch (SQLException ex) {
            return new ArrayList<>();
        }
        List<Horario> r = new ArrayList<>();
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getEstado() == 1 && h.getIdAsignatura() == idAsignatura) {
                r.add(h);
            }
        }
        return r;
    }

    /**
     * Filtra y obtiene los horarios activos basándose en un día de la semana predeterminado.
     *
     * @param diaSemana Texto descriptivo del día de la semana.
     * @return List que agrupa las asignaciones horarias vigentes para ese día.
     */
    public List<Horario> listarActivosPorDia(String diaSemana) {
        String dia = normalizarDia(diaSemana);
        if (dia == null) {
            return new ArrayList<>();
        }
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.listarActivosPorDia(dia);
            }
        } catch (SQLException ex) {
            return new ArrayList<>();
        }
        List<Horario> r = new ArrayList<>();
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getEstado() == 1 && dia.equals(normalizarDia(h.getDiaSemana()))) {
                r.add(h);
            }
        }
        return r;
    }

    /**
     * Obtiene los elementos de horario activos configurados para dictarse dentro de un espacio o aula.
     *
     * @param idAula Identificador primario del aula física.
     * @return List conteniendo los horarios asociados al aula especificada.
     */
    public List<Horario> listarActivosPorAula(int idAula) {
        try {
            // Operación orientada a base de datos persistente (JDBC)
            if (jdbc) {
                return horarioDAO.listarActivosPorAula(idAula);
            }
        } catch (SQLException ex) {
            return new ArrayList<>();
        }
        List<Horario> r = new ArrayList<>();
        // Búsqueda secuencial iterativa sobre la colección volátil en memoria
        for (Horario h : horarios) {
            if (h.getEstado() == 1 && h.getIdAula() == idAula) {
                r.add(h);
            }
        }
        return r;
    }

    /**
     * Evalúa matemáticamente la existencia de solapamiento de tiempos entre dos rangos bajo 
     * un enfoque de intervalos semiabiertos [inicio, fin).
     *
     * @param aIni Hora de inicio del intervalo A.
     * @param aFin Hora de finalización del intervalo A.
     * @param bIni Hora de inicio del intervalo B.
     * @param bFin Hora de finalización del intervalo B.
     * @return true si se interceptan en su espacio temporal; false en caso contrario.
     */
    private static boolean solapan(Time aIni, Time aFin, Time bIni, Time bFin) {
        // Semiabierto [inicio, fin): solapan si aIni < bFin && aFin > bIni
        return aIni.before(bFin) && aFin.after(bIni);
    }

    /**
     * Calcula analíticamente el desfase neto de horas entre dos marcas de tiempo (Time).
     *
     * @param ini Hora de inicio del rango.
     * @param fin Hora de finalización del rango.
     * @return Valor numérico double representativo de la magnitud de horas transcurridas.
     */
    private static double duracionHoras(Time ini, Time fin) {
        long ms = fin.getTime() - ini.getTime();
        if (ms <= 0) {
            return 0;
        }
        // Conversión matemática directa desde milisegundos hacia horas decimales
        return ms / (1000.0 * 60.0 * 60.0);
    }

    /**
     * Suma la duración total de bloques asignados a una asignatura específica durante el ciclo semanal actual.
     *
     * @param idAsignatura      Identificador primario de la materia consultada.
     * @param excluirIdHorario Identificador de horario que será ignorado durante la sumatoria (ediciones).
     * @return Valor de horas acumuladas semanales de la asignatura.
     */
    private double sumarHorasSemanaAsignatura(int idAsignatura, Integer excluirIdHorario) {
        double total = 0;
        for (Horario h : listarActivos()) {
            if (h.getIdAsignatura() != idAsignatura) {
                continue;
            }
            if (excluirIdHorario != null && h.getIdHorario() == excluirIdHorario) {
                continue;
            }
            if (h.getHoraInicio() != null && h.getHoraFin() != null) {
                total += duracionHoras(h.getHoraInicio(), h.getHoraFin());
            }
        }
        return total;
    }

    /** Normaliza a LUNES..DOMINGO o null si no reconocido. */
    public static String normalizarDia(String dia) {
        if (dia == null) {
            return null;
        }
        // Aplica descomposición canónica y remueve marcas de acentuación por expresiones regulares
        String d = Normalizer.normalize(dia.trim().toUpperCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        switch (d) {
            case "LUNES":
            case "MARTES":
            case "MIERCOLES":
            case "JUEVES":
            case "VIERNES":
            case "SABADO":
            case "DOMINGO":
                return d;
            default:
                return null;
        }
    }
}
