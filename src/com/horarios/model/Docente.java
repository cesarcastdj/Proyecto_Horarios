package com.horarios.model;

/**
 * Representa la entidad de negocio de un Docente o profesor dentro del sistema.
 * Almacena la información de identificación legal, datos de localización,
 * vías de contacto institucional y el estado de vigencia operativa del profesor.
 * * @author Eucarys Victoria Alvarez Vargas
 * @version 1.0
 */
public class Docente {

    /** Identificador único primario del docente en el repositorio de datos. */
    private int idDocente;

    /** Documento de identidad o cédula legal del profesor. */
    private String cedula;

    /** Nombres de pila de la persona. */
    private String nombres;

    /** Apellidos familiares de la persona. */
    private String apellidos;

    /** Dirección electrónica o correo de contacto del docente. */
    private String correo;

    /** Número telefónico de red fija o móvil del docente. */
    private String telefono;

    /** Estado operativo del docente (1 para Activo/Disponible, 0 para Inactivo). */
    private int estado;

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Docente lista para ser poblada mediante métodos setters.
     */
    public Docente() {
    }

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Docente lista para ser poblada mediante métodos setters.
     */
    public Docente(int idDocente, String cedula, String nombres, String apellidos, String correo, String telefono, int estado) {
        // Muta la propiedad identificadora de la entidad con el nuevo valor recibido
        this.idDocente = idDocente;
        // Reemplaza el valor previo por la cadena especificada
        this.cedula = cedula;
        // Actualiza el campo de los nombres en el objeto actual
        this.nombres = nombres;
        // Actualiza el campo de los apellidos en el objeto actual
        this.apellidos = apellidos;
        // Modifica la dirección de correo electrónico con el nuevo valor
        this.correo = correo;
        // Modifica el número telefónico de la instancia
        this.telefono = telefono;
        // Muta el indicador de estado, permitiendo altas o bajas lógicas del profesor
        this.estado = estado;
    }

    /**
     * Obtiene el identificador primario del docente.
     *
     * @return Valor entero con el ID del docente.
     */
    public int getIdDocente() {
        // Retorna el valor actual de la clave primaria
        return idDocente;
    }

    /**
     * Establece el identificador primario del docente.
     *
     * @param idDocente El nuevo identificador único numérico.
     */
    public void setIdDocente(int idDocente) {
        // Muta la propiedad identificadora de la entidad con el nuevo valor recibido
        this.idDocente = idDocente;
    }

    /**
     * Obtiene la cédula de identidad del docente.
     *
     * @return Cadena de caracteres que representa la cédula.
     */
    public String getCedula() {
        // Retorna el documento de identidad del registro
        return cedula;
    }

    /**
     * Establece la cédula de identidad del docente.
     *
     * @param cedula La nueva cédula legal de identidad.
     */
    public void setCedula(String cedula) {
        // Reemplaza el valor previo por la cadena especificada
        this.cedula = cedula;
    }

    /**
     * Obtiene los nombres del docente.
     *
     * @return String con los nombres del docente.
     */
    public String getNombres() {
        // Devuelve el texto descriptivo de los nombres
        return nombres;
    }

    /**
     * Establece los nombres del docente.
     *
     * @param nombres Los nuevos nombres de la persona.
     */
    public void setNombres(String nombres) {
        // Actualiza el campo de los nombres en el objeto actual
        this.nombres = nombres;
    }

    /**
     * Obtiene los apellidos del docente.
     *
     * @return String con los apellidos del docente.
     */
    public String getApellidos() {
        // Devuelve el texto descriptivo de los apellidos
        return apellidos;
    }

    /**
     * Establece los apellidos del docente.
     *
     * @param apellidos Los nuevos apellidos de la persona.
     */
    public void setApellidos(String apellidos) {
        // Actualiza el campo de los apellidos en el objeto actual
        this.apellidos = apellidos;
    }

    /**
     * Obtiene el correo electrónico de contacto del docente.
     *
     * @return String con la dirección de correo electrónico.
     */
    public String getCorreo() {
        // Retorna la dirección electrónica guardada
        return correo;
    }

    /**
     * Establece el correo electrónico de contacto del docente.
     *
     * @param correo El nuevo correo electrónico.
     */
    public void setCorreo(String correo) {
        // Modifica la dirección de correo electrónico con el nuevo valor
        this.correo = correo;
    }

    /**
     * Obtiene el número de teléfono del docente.
     *
     * @return String con el teléfono registrado.
     */
    public String getTelefono() {
        // Retorna el número telefónico en formato cadena
        return telefono;
    }

    /**
     * Establece el número de teléfono del docente.
     *
     * @param telefono El nuevo número telefónico de contacto.
     */
    public void setTelefono(String telefono) {
        // Modifica el número telefónico de la instancia
        this.telefono = telefono;
    }

    /**
     * Obtiene el estado lógico actual de vigencia del docente.
     *
     * @return Un valor entero (1 para indicar estado activo, 0 para inactivo).
     */
    public int getEstado() {
        // Retorna la bandera del estado operativo
        return estado;
    }

    /**
     * Establece el estado lógico de vigencia del docente en el sistema.
     *
     * @param estado El indicador de estado (1: Activo/Vigente, 0: Inactivo).
     */
    public void setEstado(int estado) {
        // Muta el indicador de estado, permitiendo altas o bajas lógicas del profesor
        this.estado = estado;
    }
}

