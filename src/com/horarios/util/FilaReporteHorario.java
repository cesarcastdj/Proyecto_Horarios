package com.horarios.util;

/**
 * Fila para plantillas Jasper (JRBeanCollectionDataSource).
 */
public class FilaReporteHorario {

    /** Nombre textual del día de la semana (ej. "Lunes"). */
    private String dia;

    /** Rango de horas que comprende el bloque (ej. "07:00 - 07:45"). */
    private String franja;

    /** Nombre descriptivo de la materia académica. */
    private String asignatura;

    /** Nombre y apellido del profesor asignado. */
    private String docente;

    /** Identificación o nomenclatura física de la ubicación del aula. */
    private String aula;

    /** Código institucional identificador único de la asignatura. */
    private String codigoAsignatura;

    /** Cantidad acumulada o etiqueta representativa de horas académicas. */
    private String horasBloque;

    /**
     * Constructor por defecto para inicialización vacía requerida por marcos de reportes.
     */
    public FilaReporteHorario() {
    }

    public FilaReporteHorario(String dia, String franja, String asignatura, String docente, String aula,
            String codigoAsignatura, String horasBloque) {
        this.dia = dia;
        this.franja = franja;
        this.asignatura = asignatura;
        this.docente = docente;
        this.aula = aula;
        this.codigoAsignatura = codigoAsignatura;
        this.horasBloque = horasBloque;
    }

    public String getDia() {
        return dia;
    }

    public void setDia(String dia) {
        this.dia = dia;
    }

    public String getFranja() {
        return franja;
    }

    public void setFranja(String franja) {
        this.franja = franja;
    }

    public String getAsignatura() {
        return asignatura;
    }

    public void setAsignatura(String asignatura) {
        this.asignatura = asignatura;
    }

    public String getDocente() {
        return docente;
    }

    public void setDocente(String docente) {
        this.docente = docente;
    }

    public String getAula() {
        return aula;
    }

    public void setAula(String aula) {
        this.aula = aula;
    }

    public String getCodigoAsignatura() {
        return codigoAsignatura;
    }

    public void setCodigoAsignatura(String codigoAsignatura) {
        this.codigoAsignatura = codigoAsignatura;
    }

    public String getHorasBloque() {
        return horasBloque;
    }

    public void setHorasBloque(String horasBloque) {
        this.horasBloque = horasBloque;
    }
}
