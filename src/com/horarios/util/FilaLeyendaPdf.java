package com.horarios.util;

/**
 * Fila de la tabla superior del PDF (referencia código → asignatura, aula, docente).
 */
public class FilaLeyendaPdf {

    /** Índice numérico secuencial correlativo de la leyenda. */
    private Integer numero;

    /** Código abreviado o nomenclatura de referencia cruzada impresa en la cuadrícula. */
    private String ref;

    /** Código institucional identificador único de la asignatura. */
    private String codAsig;

    /** Nombre descriptivo completo de la materia académica. */
    private String nombreAsig;

    /** Identificación descriptiva o código físico de ubicación del aula. */
    private String aula;

    /** Nombre, apellido o identificación corta del docente asignado al bloque. */
    private String docente;

    /**
     * Constructor por defecto para la instanciación libre y poblado tardío vía setters.
     */
    public FilaLeyendaPdf() {
    }

    /**
     * Constructor por defecto para la instanciación libre y poblado tardío vía setters.
     */
    public FilaLeyendaPdf(Integer numero, String ref, String codAsig, String nombreAsig, String aula, String docente) {
        this.numero = numero;
        this.ref = ref;
        this.codAsig = codAsig;
        this.nombreAsig = nombreAsig;
        this.aula = aula;
        this.docente = docente;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public String getCodAsig() {
        return codAsig;
    }

    public void setCodAsig(String codAsig) {
        this.codAsig = codAsig;
    }

    public String getNombreAsig() {
        return nombreAsig;
    }

    public void setNombreAsig(String nombreAsig) {
        this.nombreAsig = nombreAsig;
    }

    public String getAula() {
        return aula;
    }

    public void setAula(String aula) {
        this.aula = aula;
    }

    public String getDocente() {
        return docente;
    }

    public void setDocente(String docente) {
        this.docente = docente;
    }
}
