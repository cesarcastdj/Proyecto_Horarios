package com.horarios.model;

/**
 * Representa la entidad de negocio de un Aula o espacio físico dentro del sistema.
 * Almacena las propiedades de la infraestructura de la institución, incluyendo su 
 * codificación única, descripción física, capacidad máxima de aforo para estudiantes 
 * y su disponibilidad operativa.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class Aula {

    /** Identificador único primario del aula en el repositorio de datos. */
    private int idAula;

    /** Código institucional alfanumérico corto que identifica el espacio físico (ej. "A-101"). */
    private String codigo;

    /** Detalle o descripción adicional sobre la ubicación o recursos del aula (ej. "Laboratorio de Computación"). */
    private String descripcion;

    /** Cantidad máxima de estudiantes o asientos permitidos simultáneamente en el espacio. */
    private int capacidad;

    /** Estado operativo del aula (1 para Activo/Disponible, 0 para Inactivo/Mantenimiento). */
    private int estado;

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Aula lista para ser poblada mediante métodos setters.
     */
    public Aula() {
    }

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Aula lista para ser poblada mediante métodos setters.
     */
    public Aula(int idAula, String codigo, String descripcion, int capacidad, int estado) {
        // Asigna el identificador único provisto al atributo de la instancia
        this.idAula = idAula;
        // Asigna el código identificador del espacio físico
        this.codigo = codigo;
        // Establece la descripción o detalles del aula
        this.descripcion = descripcion;
        // Define el límite de aforo para el control de capacidad
        this.capacidad = capacidad;
        // Configura la disponibilidad lógica inicial del espacio físico
        this.estado = estado;
    }

    /**
     * Obtiene el identificador primario del aula.
     *
     * @return Valor entero con el ID del aula.
     */
    public int getIdAula() {
        // Retorna el valor actual de la clave primaria
        return idAula;
    }

    /**
     * Establece el identificador primario del aula.
     *
     * @param idAula El nuevo identificador único numérico.
     */
    public void setIdAula(int idAula) {
        // Asigna el identificador único provisto al atributo de la instancia
        this.idAula = idAula;
    }

    /**
     * Obtiene el código alfanumérico del aula.
     *
     * @return Cadena de caracteres que representa el código del espacio.
     */
    public String getCodigo() {
        // Retorna la codificación alfanumérica registrada
        return codigo;
    }

    /**
     * Establece el código alfanumérico del aula.
     *
     * @param codigo El nuevo código institucional que se asignará al espacio.
     */
    public void setCodigo(String codigo) {
        // Asigna el código identificador del espacio físico
        this.codigo = codigo;
    }

    /**
     * Obtiene la descripción o detalles de ubicación del aula.
     *
     * @return String con la descripción del espacio físico.
     */
    public String getDescripcion() {
        // Devuelve el texto descriptivo asociado al aula
        return descripcion;
    }

    /**
     * Establece la descripción o detalles de ubicación del aula.
     *
     * @param descripcion El nuevo detalle o nombre descriptivo del ambiente.
     */
    public void setDescripcion(String descripcion) {
        // Establece la descripción o detalles del aula
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la capacidad máxima de alumnos permitida para este ambiente.
     *
     * @return Entero que representa el aforo máximo del aula.
     */
    public int getCapacidad() {
        // Devuelve el límite de asientos o aforo registrado
        return capacidad;
    }

    /**
     * Establece la capacidad máxima de alumnos permitida para este ambiente.
     *
     * @param capacidad La nueva capacidad máxima de aforo.
     */
    public void setCapacidad(int capacidad) {
        // Define el límite de aforo para el control de capacidad
        this.capacidad = capacidad;
    }

    /**
     * Obtiene el estado lógico actual de disponibilidad del aula.
     *
     * @return Un valor entero (1 para indicar estado activo, 0 para inactivo).
     */
    public int getEstado() {
        // Retorna la bandera del estado operativo
        return estado;
    }

    /**
     * Establece el estado lógico de vigencia o disponibilidad del aula en el sistema.
     *
     * @param estado El indicador de estado (1: Habilitado para horarios, 0: Deshabilitado).
     */
    public void setEstado(int estado) {
        // Configura la disponibilidad lógica inicial del espacio físico
        this.estado = estado;
    }
}

