package com.horarios.util;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Exportación PDF vía JasperReports sin dependencia de compilación (reflexión).
 */
public final class ReporteJasperUtil {

    /**
     * Constructor privado para evitar la instanciación de esta clase utilitaria.
     */
    private ReporteJasperUtil() {
    }

    /**
     * Verifica dinámicamente si las librerías de JasperReports están disponibles
     * en el entorno de ejecución (classpath).
     *
     * @return {@code true} si las clases de JasperReports se encuentran, {@code false} en caso contrario.
     */
    public static boolean isDisponible() {
        try {
            // Intenta cargar la clase principal del compilador de JasperReports
            Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    /**
     * PDF de horario estilo UNEFA: subreporte de leyenda + cuadrícula semanal.
     */
    public static void exportarHorarioDocentePdf(
            File jrxmlPrincipal,
            File jrxmlLeyenda,
            File destinoPdf,
            Map<String, Object> parametros,
            List<?> filasGrilla,
            List<?> filasLeyenda) throws Exception {
        if (!isDisponible()) {
            throw new ClassNotFoundException("JasperReports no está en lib/. Ver lib/LEEME_JASPER.txt");
        }
        // Uso de reflexión (Reflection) para evitar importaciones directas de Jasper
        Class<?> compileMgr = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
        Method compile = compileMgr.getMethod("compileReport", String.class);
        // Compilación de ambos reportes (Principal y Subreporte)
        Object subReport = compilarReporte(compile, jrxmlLeyenda);
        Object jasperReport = compilarReporte(compile, jrxmlPrincipal);

        // Preparación de los parámetros que se inyectarán en Jasper
        Map<String, Object> params = parametros != null ? new HashMap<>(parametros) : new HashMap<>();
        params.put("SUBREPORT_LEYENDA", subReport);
        params.put("LISTA_LEYENDA", filasLeyenda != null ? filasLeyenda : new java.util.ArrayList<>());

        // Creación del DataSource principal usando reflexión
        Class<?> dsClass = Class.forName("net.sf.jasperreports.engine.data.JRBeanCollectionDataSource");
        Constructor<?> dsCtor = dsClass.getConstructor(java.util.Collection.class);
        Object dataSource = dsCtor.newInstance(filasGrilla);

        // Llenado del reporte con parámetros y datos
        Class<?> fillMgr = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
        Method fill = fillMgr.getMethod("fillReport",
                Class.forName("net.sf.jasperreports.engine.JasperReport"),
                Map.class,
                Class.forName("net.sf.jasperreports.engine.JRDataSource"));
        Object jasperPrint = fill.invoke(null, jasperReport, params, dataSource);

        // Exportación final del objeto rellenado a formato PDF
        Class<?> exportMgr = Class.forName("net.sf.jasperreports.engine.JasperExportManager");
        Method export = exportMgr.getMethod("exportReportToPdfFile",
                Class.forName("net.sf.jasperreports.engine.JasperPrint"),
                String.class);
        export.invoke(null, jasperPrint, destinoPdf.getAbsolutePath());
    }

    public static void exportarBeanCollectionPdf(File archivoJrxml, File destinoPdf,
            Map<String, Object> parametros, List<?> filas) throws Exception {
        if (!isDisponible()) {
            throw new ClassNotFoundException("JasperReports no está en lib/. Ver lib/LEEME_JASPER.txt");
        }
        if (archivoJrxml == null || !archivoJrxml.isFile()) {
            throw new IllegalArgumentException("Plantilla no encontrada: " + archivoJrxml);
        }
        // Uso de reflexión (Reflection) para evitar importaciones directas de Jasper
        Class<?> compileMgr = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
        Method compile = compileMgr.getMethod("compileReport", String.class);
        Object jasperReport = compile.invoke(null, archivoJrxml.getAbsolutePath());

        // Creación del DataSource principal usando reflexión
        Class<?> dsClass = Class.forName("net.sf.jasperreports.engine.data.JRBeanCollectionDataSource");
        Constructor<?> dsCtor = dsClass.getConstructor(java.util.Collection.class);
        Object dataSource = dsCtor.newInstance(filas);

        Map<String, Object> params = parametros != null ? parametros : new HashMap<>();
        // Llenado del reporte con parámetros y datos
        Class<?> fillMgr = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
        Method fill = fillMgr.getMethod("fillReport",
                Class.forName("net.sf.jasperreports.engine.JasperReport"),
                Map.class,
                Class.forName("net.sf.jasperreports.engine.JRDataSource"));
        Object jasperPrint = fill.invoke(null, jasperReport, params, dataSource);

        // Exportación final del objeto rellenado a formato PDF
        Class<?> exportMgr = Class.forName("net.sf.jasperreports.engine.JasperExportManager");
        Method export = exportMgr.getMethod("exportReportToPdfFile",
                Class.forName("net.sf.jasperreports.engine.JasperPrint"),
                String.class);
        export.invoke(null, jasperPrint, destinoPdf.getAbsolutePath());
    }

    /**
     * Método auxiliar interno para invocar la compilación de una plantilla.
     * Maneja de forma controlada la excepción de invocación de reflexión.
     *
     * @param compile Método reflectivo para compilar.
     * @param jrxml Archivo JRXML a compilar.
     * @return El objeto JasperReport compilado.
     * @throws Exception Si ocurre cualquier error en el subproceso de compilación.
     */
    private static Object compilarReporte(Method compile, File jrxml) throws Exception {
        if (jrxml == null || !jrxml.isFile()) {
            throw new IllegalArgumentException("Plantilla no encontrada: " + jrxml);
        }
        try {
            return compile.invoke(null, jrxml.getAbsolutePath());
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // Extrae la causa raíz del error de reflexión
            Throwable cause = ite.getCause() != null ? ite.getCause() : ite;
            throw new Exception("Error en " + jrxml.getName() + ": " + cause.getMessage(), cause);
        }
    }

    /**
     * Busca y resuelve la ubicación física de un archivo de plantilla (jrxml).
     * Primero busca en directorios relativos al entorno y, como último recurso,
     * intenta extraerlo desde dentro del JAR empaquetado.
     *
     * @param nombreArchivo Nombre del archivo de plantilla a buscar (ej. "reporte.jrxml").
     * @return Objeto File apuntando a la ubicación de la plantilla, o a un temporal si se extrajo del JAR.
     */
    public static File resolverPlantilla(String nombreArchivo) {
        // Intento 1: Búsqueda directa en la carpeta reports relativa a la ejecución
        File directo = new File("reports", nombreArchivo);
        if (directo.isFile()) {
            return directo;
        }
        // Intento 2: Búsqueda relativa al directorio del usuario activo
        File cwd = new File(System.getProperty("user.dir", "."), "reports/" + nombreArchivo);
        if (cwd.isFile()) {
            return cwd;
        }
        // Intento 3: Extracción desde el classpath (útil cuando se empaqueta la app en un .jar)
        try (InputStream in = ReporteJasperUtil.class.getResourceAsStream("/reports/" + nombreArchivo)) {
            if (in != null) {
                File tmp = Files.createTempFile("jr_", "_" + nombreArchivo).toFile();
                tmp.deleteOnExit();
                Files.copy(in, tmp.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                return tmp;
            }
        } catch (Exception ignored) {
        }
        return directo;
    }
}
