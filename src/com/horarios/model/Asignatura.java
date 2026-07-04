package com.horarios.model;

/**
 * Representa la entidad de negocio de una Asignatura o unidad curricular dentro del sistema.
 * Almacena las propiedades estructurales de la cátedra, tales como su codificación única, 
 * denominación académica, el tope máximo de horas asignables a la semana y su estado operativo.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class Asignatura {

    /** Identificador único primario de la asignatura en el repositorio de datos. */
    private int idAsignatura;

    /** Código institucional alfanumérico que identifica de forma unívoca la materia. */
    private String codigo;

    /** Denominación o nombre formal de la unidad curricular. */
    private String nombre;

    /** Carga horaria máxima permitida por semana para el dictado de esta materia. */
    private int horasSemanales;

    /** Estado operativo de la asignatura (1 para Activo, 0 para Inactivo/Deshabilitado). */
    private int estado;

    /**
     * Constructor por defecto. 
     * Crea una instancia vacía de la entidad Asignatura lista para ser poblada mediante métodos setters.
     */
    public Asignatura() {
    }

    /**
     * Constructor por defecto. 
     * Crea una instancia vacía de la entidad Asignatura lista para ser poblada mediante métodos setters.
     */
    public Asignatura(int idAsignatura, String codigo, String nombre, int horasSemanales, int estado) {
        // Muta la propiedad identificadora de la entidad con el nuevo valor recibido
        this.idAsignatura = idAsignatura;
        // Reemplaza el código anterior por la cadena especificada
        this.codigo = codigo;
        // Actualiza el nombre de la materia en el objeto actual
        this.nombre = nombre;
        // Modifica el límite de horas que el validador tomará en cuenta para la agenda
        this.horasSemanales = horasSemanales;
        // Muta el indicador de estado, permitiendo activaciones o bajas lógicas
        this.estado = estado;
    }

    /**
     * Obtiene el identificador primario de la asignatura.
     *
     * @return Valor entero con el ID de la asignatura.
     */
    public int getIdAsignatura() {
        // Retorna el valor actual de la clave primaria
        return idAsignatura;
    }

    /**
     * Establece el identificador primario de la asignatura.
     *
     * @param idAsignatura El nuevo identificador único numérico.
     */
    public void setIdAsignatura(int idAsignatura) {
        // Muta la propiedad identificadora de la entidad con el nuevo valor recibido
        this.idAsignatura = idAsignatura;
    }

    /**
     * Obtiene el código alfanumérico institucional de la asignatura.
     *
     * @return Cadena de caracteres que representa el código.
     */
    public String getCodigo() {
        // Retorna la codificación alfanumérica registrada
        return codigo;
    }

    /**
     * Establece el código alfanumérico institucional de la asignatura.
     *
     * @param codigo El nuevo código único que se asignará a la materia.
     */
    public void setCodigo(String codigo) {
        // Reemplaza el código anterior por la cadena especificada
        this.codigo = codigo;
    }

    /**
     * Obtiene la denominación académica o nombre de la asignatura.
     *
     * @return String con el nombre oficial de la materia.
     */
    public String getNombre() {
        // Devuelve el texto descriptivo del nombre de la materia
        return nombre;
    }

    /**
     * Establece la denominación académica o nombre de la asignatura.
     *
     * @param nombre El nuevo nombre oficial de la unidad curricular.
     */
    public void setNombre(String nombre) {
        // Actualiza el nombre de la materia en el objeto actual
        this.nombre = nombre;
    }

    /**
     * Obtiene el límite de horas semanales permitidas para planificar esta asignatura.
     * Este valor es crucial para el motor de colisiones al validar restricciones.
     *
     * @return Entero que representa la carga horaria semanal máxima.
     */
    public int getHorasSemanales() {
        // Devuelve el volumen total de horas asignadas semanalmente
        return horasSemanales;
    }

    /**
     * Establece el límite de horas semanales permitidas para planificar esta asignatura.
     *
     * @param horasSemanales El nuevo tope de horas permitidas a la semana.
     */
    public void setHorasSemanales(int horasSemanales) {
        // Modifica el límite de horas que el validador tomará en cuenta para la agenda
        this.horasSemanales = horasSemanales;
    }

    /**
     * Obtiene el estado lógico actual de validez del registro.
     *
     * @return Un valor entero (1 para indicar estado activo, 0 para inactivo).
     */
    public int getEstado() {
        // Retorna la bandera del estado operativo
        return estado;
    }

    /**
     * Establece el estado lógico de vigencia para la asignatura en el sistema.
     *
     * @param estado El indicador de estado (1: Habilitado para horarios, 0: Deshabilitado).
     */
    public void setEstado(int estado) {
        // Muta el indicador de estado, permitiendo activaciones o bajas lógicas
        this.estado = estado;
    }
}

