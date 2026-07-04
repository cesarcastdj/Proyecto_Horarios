package com.horarios.model;

import java.sql.Time;
import java.sql.Timestamp;

/**
 * Representa la entidad relacional medular que mapea un bloque de planificación horaria.
 * Asocia las llaves foráneas de Docente, Asignatura y Aula vinculándolas en un espacio-tiempo 
 * determinado por el día de la semana, la hora de inicio y la hora de conclusión, 
 * además de registrar trazas de auditoría del creador del registro.
 * * @author 
 * @version 1.0
 */
public class Horario {

    /** Identificador único primario del bloque de horario en la persistencia. */
    private int idHorario;

    /** Identificador (foráneo) del docente asignado al bloque. */
    private int idDocente;

    /** Identificador (foráneo) de la asignatura que se impartirá. */
    private int idAsignatura;

    /** Identificador (foráneo) del aula o ambiente físico asignado. */
    private int idAula;

    /** Literal que define el día asignado (ej. "LUNES", "MARTES"). */
    private String diaSemana;

    /** Instancia Time que denota la hora exacta del inicio de la sesión académica. */
    private Time horaInicio;

    /** Instancia Time que denota la hora exacta de finalización de la sesión académica. */
    private Time horaFin;

    /** Identificador numérico del usuario del sistema que generó el registro. */
    private int usuarioCreador;

    /** Estampa de tiempo exacta (Timestamp) en la que el registro se asentó. */
    private Timestamp fechaRegistro;

    /** Estado operativo del horario (1 para Activo/Vigente, 0 para Eliminado lógico). */
    private int estado;

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Horario lista para ser poblada mediante métodos setters.
     */
    public Horario() {
    }

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Horario lista para ser poblada mediante métodos setters.
     */
    public Horario(int idHorario, int idDocente, int idAsignatura, int idAula, String diaSemana, Time horaInicio, Time horaFin, int usuarioCreador, Timestamp fechaRegistro, int estado) {
        // Muta la propiedad identificadora de la entidad con el nuevo valor recibido
        this.idHorario = idHorario;
        // Actualiza el ID del docente asignado a este bloque de tiempo
        this.idDocente = idDocente;
        // Actualiza el ID de la asignatura ligada a esta celda
        this.idAsignatura = idAsignatura;
        // Actualiza el ID del espacio físico que albergará la cátedra
        this.idAula = idAula;
        // Reemplaza el literal del día por el nuevo valor
        this.diaSemana = diaSemana;
        // Modifica la propiedad de la hora de inicio
        this.horaInicio = horaInicio;
        // Modifica la propiedad de la hora de fin
        this.horaFin = horaFin;
        // Modifica el valor del usuario creador de la celda
        this.usuarioCreador = usuarioCreador;
        // Actualiza el registro cronológico del elemento
        this.fechaRegistro = fechaRegistro;
        // Cambia la disponibilidad del horario, habilitándolo o deshabilitándolo lógicamente
        this.estado = estado;
    }

    /**
     * Obtiene el identificador primario del bloque horario.
     *
     * @return Valor entero con el ID del horario.
     */
    public int getIdHorario() {
        // Retorna el valor actual de la clave primaria
        return idHorario;
    }

    /**
     * Establece el identificador primario del bloque horario.
     *
     * @param idHorario El nuevo identificador único numérico.
     */
    public void setIdHorario(int idHorario) {
        // Muta la propiedad identificadora de la entidad con el nuevo valor recibido
        this.idHorario = idHorario;
    }

    /**
     * Obtiene el identificador del docente vinculado a este bloque.
     *
     * @return ID del docente asignado.
     */
    public int getIdDocente() {
        // Devuelve el código foráneo correspondiente al docente
        return idDocente;
    }

    /**
     * Vincula un docente a este bloque por medio de su identificador.
     *
     * @param idDocente ID del docente a asignar.
     */
    public void setIdDocente(int idDocente) {
        // Actualiza el ID del docente asignado a este bloque de tiempo
        this.idDocente = idDocente;
    }

    /**
     * Obtiene el identificador de la asignatura vinculada a este bloque.
     *
     * @return ID de la asignatura programada.
     */
    public int getIdAsignatura() {
        // Devuelve el código foráneo correspondiente a la asignatura
        return idAsignatura;
    }

    /**
     * Vincula una asignatura a este bloque por medio de su identificador.
     *
     * @param idAsignatura ID de la asignatura a programar.
     */
    public void setIdAsignatura(int idAsignatura) {
        // Actualiza el ID de la asignatura ligada a esta celda
        this.idAsignatura = idAsignatura;
    }

    /**
     * Obtiene el identificador del aula vinculada a este bloque.
     *
     * @return ID del aula asignada.
     */
    public int getIdAula() {
        // Devuelve el código foráneo correspondiente al aula
        return idAula;
    }

    /**
     * Vincula un aula física a este bloque por medio de su identificador.
     *
     * @param idAula ID del aula a asignar.
     */
    public void setIdAula(int idAula) {
        // Actualiza el ID del espacio físico que albergará la cátedra
        this.idAula = idAula;
    }

    /**
     * Obtiene la cadena de texto que indica el día de la semana.
     *
     * @return String del día de la semana.
     */
    public String getDiaSemana() {
        // Retorna el texto del día de la semana
        return diaSemana;
    }

    /**
     * Configura el día de la semana aplicable al horario.
     *
     * @param diaSemana El día asignado (ej. "Lunes").
     */
    public void setDiaSemana(String diaSemana) {
        // Reemplaza el literal del día por el nuevo valor
        this.diaSemana = diaSemana;
    }

    /**
     * Obtiene la hora de inicio pactada para el bloque.
     *
     * @return Instancia Time con la hora de inicio.
     */
    public Time getHoraInicio() {
        // Devuelve el objeto Time indicador del inicio
        return horaInicio;
    }

    /**
     * Configura la hora de inicio pactada para el bloque.
     *
     * @param horaInicio La nueva hora de inicio.
     */
    public void setHoraInicio(Time horaInicio) {
        // Modifica la propiedad de la hora de inicio
        this.horaInicio = horaInicio;
    }

    /**
     * Obtiene la hora de finalización pactada para el bloque.
     *
     * @return Instancia Time con la hora de fin.
     */
    public Time getHoraFin() {
        // Devuelve el objeto Time indicador del fin
        return horaFin;
    }

    /**
     * Configura la hora de finalización pactada para el bloque.
     *
     * @param horaFin La nueva hora de conclusión.
     */
    public void setHoraFin(Time horaFin) {
        // Modifica la propiedad de la hora de fin
        this.horaFin = horaFin;
    }

    /**
     * Obtiene el identificador del usuario que registró el bloque.
     *
     * @return ID del usuario creador.
     */
    public int getUsuarioCreador() {
        // Retorna la clave identificadora del creador del registro
        return usuarioCreador;
    }

    /**
     * Registra de forma interna el ID del usuario operativo que crea la entidad.
     *
     * @param usuarioCreador ID del usuario del sistema.
     */
    public void setUsuarioCreador(int usuarioCreador) {
        // Modifica el valor del usuario creador de la celda
        this.usuarioCreador = usuarioCreador;
    }

    /**
     * Obtiene la estampa cronológica exacta de la inserción del registro.
     *
     * @return Instancia Timestamp de control de auditoría.
     */
    public Timestamp getFechaRegistro() {
        // Devuelve la marca temporal con la fecha y hora de inserción
        return fechaRegistro;
    }

    /**
     * Asigna la marca temporal en la que fue persistido el elemento.
     *
     * @param fechaRegistro Timestamp actual de almacenamiento.
     */
    public void setFechaRegistro(Timestamp fechaRegistro) {
        // Actualiza el registro cronológico del elemento
        this.fechaRegistro = fechaRegistro;
    }

    /**
     * Obtiene la bandera de validez u operatividad lógica.
     *
     * @return Entero representativo del estado (1: Activo, 0: Inactivo).
     */
    public int getEstado() {
        // Retorna la bandera del estado operativo
        return estado;
    }

    /**
     * Realiza un cambio sobre el estado de vigencia del bloque de horario.
     *
     * @param estado Indicador numérico (1: Activo, 0: Inactivo/Omitido).
     */
    public void setEstado(int estado) {
        // Cambia la disponibilidad del horario, habilitándolo o deshabilitándolo lógicamente
        this.estado = estado;
    }
}

