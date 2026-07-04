package com.horarios.model;

/**
 * Representa la entidad de negocio de un Usuario dentro del sistema de seguridad y acceso.
 * Almacena las credenciales de autenticación, el rol asignado para el control de permisos, 
 * el estado operativo de la cuenta y los datos personales complementarios que facilitan 
 * la vinculación directa con otros módulos del sistema (como Docentes).
 * * @author 
 * @version 1.0
 */
public class Usuario {

    /** Identificador único primario del usuario en el repositorio de datos. */
    private int idUsuario;

    /** Nombre de usuario alfanumérico único utilizado para iniciar sesión. */
    private String username;

    /** Contraseña o credencial secreta de autenticación asociada a la cuenta. */
    private String password;

    /** Perfil o nivel de privilegios asignado al usuario (ej. "ADMINISTRADOR", "DOCENTE"). */
    private String rol;

    /** Estado operativo de la cuenta (1 para Activo/Habilitado, 0 para Inactivo/Bloqueado). */
    private int estado;
    /** Datos personales opcionales (p. ej. docente); si vienen vacíos se puede completar desde módulo Docentes. */
    private String cedula;

    /** Nombres de pila de la persona asociada a la cuenta. */
    private String nombres;

    /** Apellidos familiares de la persona asociada a la cuenta. */
    private String apellidos;

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Usuario lista para ser poblada mediante métodos setters.
     */
    public Usuario() {
    }

    /**
     * Constructor por defecto.
     * Crea una instancia vacía de la entidad Usuario lista para ser poblada mediante métodos setters.
     */
    public Usuario(int idUsuario, String username, String password, String rol, int estado) {
        // Muta la propiedad identificadora con el valor recibido
        this.idUsuario = idUsuario;
        // Reemplaza el identificador alfanumérico de acceso
        this.username = username;
        // Actualiza el secreto de autenticación
        this.password = password;
        // Configura la etiqueta del perfil de seguridad
        this.rol = rol;
        // Modifica la validez de la cuenta en las validaciones de login
        this.estado = estado;
    }

    /**
     * Obtiene el identificador primario del usuario.
     *
     * @return Valor entero con el ID del usuario.
     */
    public int getIdUsuario() {
        // Retorna el valor actual de la clave primaria
        return idUsuario;
    }

    /**
     * Establece el identificador primario del usuario.
     *
     * @param idUsuario El nuevo identificador único numérico.
     */
    public void setIdUsuario(int idUsuario) {
        // Muta la propiedad identificadora con el valor recibido
        this.idUsuario = idUsuario;
    }

    /**
     * Obtiene el nombre de usuario de acceso.
     *
     * @return Cadena que contiene el nombre de usuario.
     */
    public String getUsername() {
        // Retorna el nombre de la cuenta de acceso
        return username;
    }

    /**
     * Establece el nombre de usuario para el inicio de sesión.
     *
     * @param username El nuevo nombre de usuario alfanumérico.
     */
    public void setUsername(String username) {
        // Reemplaza el identificador alfanumérico de acceso
        this.username = username;
    }

    /**
     * Obtiene la contraseña almacenada de la cuenta.
     *
     * @return Cadena con la clave secreta.
     */
    public String getPassword() {
        // Retorna la clave secreta de la instancia
        return password;
    }

    /**
     * Establece la credencial de contraseña de la cuenta.
     *
     * @param password La nueva clave de seguridad.
     */
    public void setPassword(String password) {
        // Actualiza el secreto de autenticación
        this.password = password;
    }

    /**
     * Obtiene el rol o perfil de permisos del usuario.
     *
     * @return String representativo del nivel de privilegios.
     */
    public String getRol() {
        // Devuelve el rol asignado al operario
        return rol;
    }

    /**
     * Establece el rol o perfil de permisos del usuario para restringir opciones en las vistas.
     *
     * @param rol El nuevo rol institucional.
     */
    public void setRol(String rol) {
        // Configura la etiqueta del perfil de seguridad
        this.rol = rol;
    }

    /**
     * Obtiene la bandera lógica de operatividad de la cuenta.
     *
     * @return Un valor entero (1 para indicar cuenta activa, 0 para inactiva/suspendida).
     */
    public int getEstado() {
        // Retorna la bandera del estado de la cuenta
        return estado;
    }

    /**
     * Establece el estado de vigencia u operatividad del usuario en el control de acceso.
     *
     * @param estado El indicador de estado (1: Habilitado para ingresar, 0: Denegado).
     */
    public void setEstado(int estado) {
        // Modifica la validez de la cuenta en las validaciones de login
        this.estado = estado;
    }

    /**
     * Obtiene la cédula o documento de identidad legal.
     *
     * @return Cadena de caracteres con la cédula del usuario, o null si está vacía.
     */
    public String getCedula() {
        // Retorna la identificación legal del usuario
        return cedula;
    }

    /**
     * Establece el número de cédula o documento de identidad legal.
     *
     * @param cedula La nueva cédula de identidad.
     */
    public void setCedula(String cedula) {
        // Actualiza la propiedad de identificación legal
        this.cedula = cedula;
    }

    /**
     * Obtiene los nombres de la persona asociada a la cuenta.
     *
     * @return String conteniendo los nombres.
     */
    public String getNombres() {
        // Retorna el campo de nombres de pila
        return nombres;
    }

    /**
     * Establece los nombres de la persona asociada a la cuenta.
     *
     * @param nombres Los nombres del usuario.
     */
    public void setNombres(String nombres) {
        // Modifica los nombres de la instancia
        this.nombres = nombres;
    }

    /**
     * Obtiene los apellidos de la persona asociada a la cuenta.
     *
     * @return String conteniendo los apellidos.
     */
    public String getApellidos() {
        // Retorna el campo de apellidos familiares
        return apellidos;
    }

    /**
     * Establece los apellidos de la persona asociada a la cuenta.
     *
     * @param apellidos Los apellidos del usuario.
     */
    public void setApellidos(String apellidos) {
        // Modifica los apellidos de la instancia
        this.apellidos = apellidos;
    }

    /** Nombre completo para la interfaz; si no hay nombres, usa el username. */
    public String getNombreParaMostrar() {
        // Limpia espacios periféricos de los nombres o asigna vacío si es nulo
        String nom = nombres != null ? nombres.trim() : "";
        // Limpia espacios periféricos de los apellidos o asigna vacío si es nulo
        String ape = apellidos != null ? apellidos.trim() : "";
        // Concatena ambas cadenas separadas por un espacio común eliminando holguras residuales
        String completo = (nom + " " + ape).trim();
        // Cláusula de control: si el resultado consolidado contiene caracteres válidos, lo retorna
        if (!completo.isEmpty()) {
            return completo;
        }
        // Caída por defecto: si no posee datos personales, retorna el username sanitizado
        return username != null ? username.trim() : "";
    }

    /** Texto de sesión: «Usuario: Nombre Apellido (ROL)». */
    public String getEtiquetaSesion() {
        // Verifica si el perfil de rol carece de asignación formal
        if (rol == null || rol.trim().isEmpty()) {
            // Recupera la mejor denominación descriptiva de la persona
            String nombre = getNombreParaMostrar();
            // Retorna un literal de control anónimo si la denominación está totalmente vacía
            return nombre.isEmpty() ? "Usuario: (no definido)" : "Usuario: " + nombre;
        }
        // Retorna el formato estandarizado inyectando el nombre resuelto y el token del rol
        return "Usuario: " + getNombreParaMostrar() + " (" + rol + ")";
    }
}

