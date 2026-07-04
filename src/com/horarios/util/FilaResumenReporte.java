package com.horarios.util;

/**
 * Representación estructurada de una fila destinada a reportes estadísticos o resúmenes del sistema.
 * Agrupa de forma asociativa el identificador de un módulo junto a su volumetría de registros activos.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class FilaResumenReporte {

    /** Nombre descriptivo del módulo evaluado (ej. "Usuarios", "Docentes"). */
    private String modulo;

    /** Volumen numérico total de entidades contabilizadas en el módulo. */
    private Integer cantidad;

    /**
     * Constructor por defecto requerido para la instanciación libre de la estructura.
     */
    public FilaResumenReporte() {
    }

    /**
     * Constructor por defecto requerido para la instanciación libre de la estructura.
     */
    public FilaResumenReporte(String modulo, Integer cantidad) {
        this.modulo = modulo;
        this.cantidad = cantidad;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
