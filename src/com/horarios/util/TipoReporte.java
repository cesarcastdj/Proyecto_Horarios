package com.horarios.util;

/**
 * Enumerador que define las categorías o ventanas temporales disponibles
 * para el filtrado en la generación de reportes del sistema.
 * * @author 
 * @version 1.0
 */
public enum TipoReporte {
    // Todos los registros disponibles sin importar su fecha.
    GENERAL("General", 0),
    // Registros insertados/actualizados durante los últimos 7 días.
    SEMANAL("Semanal", 7),
    // Registros insertados/actualizados durante los últimos 15 días.
    QUINCENAL("Quincenal", 15),
    // Registros insertados/actualizados durante los últimos 30 días.
    MENSUAL("Mensual", 30);

    private final String etiqueta;
    private final int diasAtras;

    /**
     * Constructor del enumerador.
     *
     * @param etiqueta Nombre visible a mostrar en interfaces UI.
     * @param diasAtras Valor numérico para calcular deltaj de tiempo limitante.
     */
    TipoReporte(String etiqueta, int diasAtras) {
        this.etiqueta = etiqueta;
        this.diasAtras = diasAtras;
    }

    /**
     * Retorna el texto legible para componentes visuales como ComboBoxes.
     *
     * @return Etiqueta del enumerador.
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Retorna la constante de días utilizada como offset para el filtro en BD.
     *
     * @return Cantidad de días hacia atrás.
     */
    public int getDiasAtras() {
        return diasAtras;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
