package com.horarios.util;

import com.horarios.controller.AsignaturaController;
import com.horarios.controller.AulaController;
import com.horarios.controller.DocenteController;
import com.horarios.controller.HorarioController;
import com.horarios.model.Asignatura;
import com.horarios.model.Aula;
import com.horarios.model.Docente;
import com.horarios.model.Horario;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Construye leyenda y cuadrícula del PDF alineadas con la vista de {@code HorarioPanel}.
 * No existe campo «sección» en el sistema; la columna equivalente es <b>AULA</b>.
 */
public final class ReporteHorarioLayoutBuilder {

    private static final int SLOT_MINUTOS = 30;
    private static final int MINUTOS_DEF_INI = 7 * 60;
    private static final int MINUTOS_DEF_FIN = 22 * 60;
    private static final String[] DIAS_LUN_A_DOM = {
        "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"
    };

    /**
     * Constructor privado para evitar la instanciación de esta clase utilitaria.
     */
    private ReporteHorarioLayoutBuilder() {
    }

    public static List<FilaLeyendaPdf> construirLeyenda(
            List<Horario> horarios,
            DocenteController docenteController,
            AsignaturaController asignaturaController,
            AulaController aulaController) {
        // Se utiliza un LinkedHashMap para mantener el orden de inserción inicial y evitar duplicados
        Map<String, FilaLeyendaPdf> map = new LinkedHashMap<>();
        // Determinar la hora mínima de inicio y máxima de fin entre todos los horarios
        for (Horario h : horarios) {
            // Generación de una clave única para identificar la combinación exacta
            String clave = h.getIdAsignatura() + "|" + h.getIdDocente() + "|" + h.getIdAula();
            if (map.containsKey(clave)) {
                continue;
            }
            // Obtención de las entidades a partir de sus respectivos controladores
            Asignatura a = asignaturaController != null ? asignaturaController.buscarPorId(h.getIdAsignatura()) : null;
            Docente d = docenteController != null ? docenteController.buscarPorId(h.getIdDocente()) : null;
            Aula au = aulaController != null ? aulaController.buscarPorId(h.getIdAula()) : null;
            // Extracción y formateo seguro de los atributos (evitando NullPointerException)
            String cod = a != null && a.getCodigo() != null ? a.getCodigo().trim() : "?";
            String nom = a != null && a.getNombre() != null ? a.getNombre().trim().toUpperCase(Locale.ROOT) : "";
            String aula = au != null && au.getCodigo() != null ? au.getCodigo().trim().toUpperCase(Locale.ROOT) : "";
            String doc = formatearDocentePdf(d);
            map.put(clave, new FilaLeyendaPdf(0, "", cod, nom, aula, doc));
        }
        // Conversión del mapa a lista para proceder con el ordenamiento
        List<FilaLeyendaPdf> filas = new ArrayList<>(map.values());
        filas.sort(Comparator.comparing((FilaLeyendaPdf f) -> f.getCodAsig().toLowerCase(Locale.ROOT))
                .thenComparing(f -> f.getDocente().toLowerCase(Locale.ROOT)));
        // Asignación de índices secuenciales a la leyenda (1, 2, 3...)
        for (int i = 0; i < filas.size(); i++) {
            FilaLeyendaPdf f = filas.get(i);
            filas.set(i, new FilaLeyendaPdf(i + 1, String.format("%02d", i + 1),
                    f.getCodAsig(), f.getNombreAsig(), f.getAula(), f.getDocente()));
        }
        return filas;
    }

    public static List<FilaGrillaPdf> construirGrilla(
            List<Horario> horarios,
            AsignaturaController asignaturaController) {
        List<FilaGrillaPdf> filas = new ArrayList<>();
        if (horarios == null || horarios.isEmpty()) {
            return filas;
        }
        int minM = Integer.MAX_VALUE;
        int maxM = Integer.MIN_VALUE;
        // Determinar la hora mínima de inicio y máxima de fin entre todos los horarios
        for (Horario h : horarios) {
            if (h.getHoraInicio() != null && h.getHoraFin() != null) {
                int a = minutosDia(h.getHoraInicio());
                int b = minutosDia(h.getHoraFin());
                // Redondeamos los límites a múltiplos del tamaño del slot (ej. 30 min)
                minM = Math.min(minM, redondearAbajo(a, SLOT_MINUTOS));
                maxM = Math.max(maxM, redondearArriba(b, SLOT_MINUTOS));
            }
        }
        // Valores por defecto en caso de no poder calcular el rango
        if (minM == Integer.MAX_VALUE || maxM == Integer.MIN_VALUE) {
            minM = MINUTOS_DEF_INI;
            maxM = MINUTOS_DEF_INI + SLOT_MINUTOS * 4;
        }
        // Construcción de la grilla iterando por cada bloque de tiempo (slot)
        for (int slotIni = minM; slotIni < maxM; slotIni += SLOT_MINUTOS) {
            int slotFin = slotIni + SLOT_MINUTOS;
            // Se omiten los bloques completamente vacíos para ahorrar espacio en el reporte
            if (!franjaConContenido(horarios, slotIni, slotFin)) {
                continue;
            }
            // Generación de la fila para la grilla correspondiente a los 7 días de la semana
            filas.add(new FilaGrillaPdf(
                    formatoRango(slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 0, slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 1, slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 2, slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 3, slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 4, slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 5, slotIni, slotFin),
                    textoCelda(horarios, asignaturaController, 6, slotIni, slotFin)));
        }
        return filas;
    }

    /** Solo filas de franja donde al menos un día tiene clase (evita huecos vacíos hasta las 22:00). */
    private static boolean franjaConContenido(List<Horario> horarios, int slotIni, int slotFin) {
        for (int d = 0; d < 7; d++) {
            if (!horariosEnSlot(horarios, d, slotIni, slotFin).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene el texto representativo (código de asignatura) que se mostrará en una celda
     * específica de la cuadrícula, para un día y un bloque de tiempo determinados.
     *
     * @param lista Lista general de horarios.
     * @param ac Controlador de asignatura para extraer el código.
     * @param diaIndex Índice del día de la semana (0 = Lunes, 6 = Domingo).
     * @param slotIni Minuto de inicio de la celda.
     * @param slotFin Minuto de fin de la celda.
     * @return El código(s) de la asignatura a renderizar. Si hay más de una, las concatena con " / ".
     */
    private static String textoCelda(List<Horario> lista, AsignaturaController ac, int diaIndex, int slotIni, int slotFin) {
        List<Horario> enSlot = horariosEnSlot(lista, diaIndex, slotIni, slotFin);
        if (enSlot.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        // Concatena los códigos si coinciden múltiples horarios en la misma celda
        for (int k = 0; k < enSlot.size(); k++) {
            if (k > 0) {
                sb.append(" / ");
            }
            sb.append(codigoAsignatura(enSlot.get(k), ac));
        }
        return sb.toString();
    }

    /**
     * Extrae de forma segura el código de la asignatura asociado a un objeto Horario.
     *
     * @param h Objeto Horario.
     * @param ac Controlador de Asignaturas.
     * @return El código de la asignatura sin espacios extras, o cadena vacía si no existe.
     */
    private static String codigoAsignatura(Horario h, AsignaturaController ac) {
        if (h == null) {
            return "";
        }
        Asignatura a = ac != null ? ac.buscarPorId(h.getIdAsignatura()) : null;
        return a != null && a.getCodigo() != null ? a.getCodigo().trim() : "";
    }

    /**
     * Filtra la lista global de horarios y retorna únicamente aquellos que se solapan
     * con el bloque de tiempo (slot) de un día en específico.
     *
     * @param lista Lista general de horarios.
     * @param diaIndex Índice del día de la semana objetivo (0 a 6).
     * @param slotIni Límite inferior de la franja de tiempo en minutos.
     * @param slotFin Límite superior de la franja de tiempo en minutos.
     * @return Lista de horarios coincidentes con las coordenadas día-hora.
     */
    private static List<Horario> horariosEnSlot(List<Horario> lista, int diaIndex, int slotIni, int slotFin) {
        List<Horario> r = new ArrayList<>();
        for (Horario h : lista) {
            String nd = HorarioController.normalizarDia(h.getDiaSemana());
            if (nd == null || indiceDia(nd) != diaIndex) {
                continue;
            }
            if (h.getHoraInicio() == null || h.getHoraFin() == null) {
                continue;
            }
            int a = minutosDia(h.getHoraInicio());
            int b = minutosDia(h.getHoraFin());
            // Verificación de solapamiento de rangos de tiempo
            if (a < slotFin && b > slotIni) {
                r.add(h);
            }
        }
        return r;
    }

    /**
     * Genera el nombre del docente formateado para su impresión en el PDF,
     * juntando apellidos y nombres en mayúsculas.
     *
     * @param d Objeto de la entidad Docente.
     * @return Cadena con el formato "APELLIDOS NOMBRES".
     */
    private static String formatearDocentePdf(Docente d) {
        if (d == null) {
            return "";
        }
        String ap = d.getApellidos() != null ? d.getApellidos().trim() : "";
        String no = d.getNombres() != null ? d.getNombres().trim() : "";
        String completo = (ap + " " + no).trim();
        return completo.toUpperCase(Locale.ROOT);
    }

    /**
     * Convierte la cadena de texto de un día en su índice numérico correspondiente
     * de 0 a 6, empezando por el Lunes.
     *
     * @param normalizado El nombre del día normalizado (en mayúsculas, sin acentos).
     * @return Un entero entre 0 y 6, o -1 si el día no es reconocido.
     */
    private static int indiceDia(String normalizado) {
        switch (normalizado) {
            case "LUNES":
                return 0;
            case "MARTES":
                return 1;
            case "MIERCOLES":
                return 2;
            case "JUEVES":
                return 3;
            case "VIERNES":
                return 4;
            case "SABADO":
                return 5;
            case "DOMINGO":
                return 6;
            default:
                return -1;
        }
    }

    @SuppressWarnings("deprecation")
    private static int minutosDia(Time t) {
        return t.getHours() * 60 + t.getMinutes();
    }

    /**
     * Trunca o redondea hacia abajo un valor en minutos a un múltiplo del escalón (step).
     * Por ejemplo, si step es 30 y el min es 45, retornará 30.
     *
     * @param min El valor en minutos a evaluar.
     * @param step El múltiplo o tamaño de la franja (ej. 30).
     * @return Minuto redondeado hacia el límite inferior.
     */
    private static int redondearAbajo(int min, int step) {
        return (min / step) * step;
    }

    /**
     * Redondea hacia arriba un valor en minutos a un múltiplo del escalón (step).
     * Por ejemplo, si step es 30 y el min es 45, retornará 60.
     *
     * @param min El valor en minutos a evaluar.
     * @param step El múltiplo o tamaño de la franja (ej. 30).
     * @return Minuto redondeado hacia el límite superior.
     */
    private static int redondearArriba(int min, int step) {
        return ((min + step - 1) / step) * step;
    }

    /**
     * Formatea un rango de tiempo en base a sus minutos transcurridos en una
     * representación de reloj estándar.
     *
     * @param iniMin Minuto inicial.
     * @param finMin Minuto final.
     * @return Una cadena en el formato de reloj: "HH:MM – HH:MM".
     */
    private static String formatoRango(int iniMin, int finMin) {
        return String.format("%02d:%02d – %02d:%02d", iniMin / 60, iniMin % 60, finMin / 60, finMin % 60);
    }
}
