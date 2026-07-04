package com.horarios.util;

/**
 * Una fila de la cuadrícula semanal del PDF (franja horaria × días).
 */
public class FilaGrillaPdf {

    /** Representación textual del intervalo de tiempo (ej. "07:00 - 07:45"). */
    private String entSal;

    /** Contenido de asignaciones planificadas para el día Lunes. */
    private String lun;

    /** Contenido de asignaciones planificadas para el día Martes. */
    private String mar;

    /** Contenido de asignaciones planificadas para el día Miércoles. */
    private String mie;

    /** Contenido de asignaciones planificadas para el día Jueves. */
    private String jue;

    /** Contenido de asignaciones planificadas para el día Viernes. */
    private String vie;

    /** Contenido de asignaciones planificadas para el día Sábado. */
    private String sab;

    /** Contenido de asignaciones planificadas para el día Domingo. */
    private String dom;

    /**
     * Constructor por defecto requerido para marcos de mapeo y estructuración en vacío.
     */
    public FilaGrillaPdf() {
    }

    /**
     * Constructor por defecto requerido para marcos de mapeo y estructuración en vacío.
     */
    public FilaGrillaPdf(String entSal, String lun, String mar, String mie, String jue, String vie, String sab, String dom) {
        this.entSal = entSal;
        this.lun = lun;
        this.mar = mar;
        this.mie = mie;
        this.jue = jue;
        this.vie = vie;
        this.sab = sab;
        this.dom = dom;
    }

    public String getEntSal() {
        return entSal;
    }

    public void setEntSal(String entSal) {
        this.entSal = entSal;
    }

    public String getLun() {
        return lun;
    }

    public void setLun(String lun) {
        this.lun = lun;
    }

    public String getMar() {
        return mar;
    }

    public void setMar(String mar) {
        this.mar = mar;
    }

    public String getMie() {
        return mie;
    }

    public void setMie(String mie) {
        this.mie = mie;
    }

    public String getJue() {
        return jue;
    }

    public void setJue(String jue) {
        this.jue = jue;
    }

    public String getVie() {
        return vie;
    }

    public void setVie(String vie) {
        this.vie = vie;
    }

    public String getSab() {
        return sab;
    }

    public void setSab(String sab) {
        this.sab = sab;
    }

    public String getDom() {
        return dom;
    }

    public void setDom(String dom) {
        this.dom = dom;
    }
}
