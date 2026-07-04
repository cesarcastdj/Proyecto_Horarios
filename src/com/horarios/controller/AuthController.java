package com.horarios.controller;



import com.horarios.model.Usuario;

import com.horarios.util.PasswordUtil;

import com.horarios.util.ValidacionSeguridad;



/**
 * Controlador encargado de la autenticación y validación de credenciales 
 * de los usuarios para el ingreso al sistema.
 * * @author 
 * @version 1.0
 */
public class AuthController {



    /** Controlador de usuarios utilizado para consultar la información en la persistencia. */
    private final UsuarioController usuarioController;

    /** Almacena el mensaje descriptivo del último error ocurrido durante el proceso de autenticación. */
    private String ultimoError;



    /**
     * Constructor que inicializa el controlador de autenticación con su dependencia requerida.
     *
     * @param usuarioController El controlador de usuarios que provee acceso a los datos.
     */
    public AuthController(UsuarioController usuarioController) {

        this.usuarioController = usuarioController;

    }



    /**
     * Obtiene el mensaje del último error registrado en el controlador.
     *
     * @return Un String con el detalle del error, o null si no hay errores recientes.
     */
    public String getUltimoError() {

        return ultimoError;

    }



    /**
     * Realiza la verificación de credenciales para iniciar sesión en el sistema.
     * Valida la estructura del nombre de usuario, la contraseña, el estado del usuario 
     * y la coincidencia del hash de seguridad.
     *
     * @param username El nombre de usuario ingresado en el formulario.
     * @param password La contraseña en texto plano ingresada en el formulario.
     * @return El objeto Usuario autenticado si las credenciales son válidas; null en caso contrario.
     */
    public Usuario autenticar(String username, String password) {

        // Inicializa el estado del error en nulo al comenzar un nuevo intento
        ultimoError = null;

        // Verifica que la dependencia del servicio de usuarios esté disponible
        if (usuarioController == null) {

            ultimoError = "Servicio de usuarios no disponible.";

            return null;

        }

        // Realiza las validaciones de seguridad sintáctica sobre el nombre de usuario
        String errUser = ValidacionSeguridad.validarUsernameLogin(username);

        if (errUser != null) {

            ultimoError = errUser;

            return null;

        }

        // Realiza las validaciones de seguridad sintáctica sobre la contraseña
        String errPwd = ValidacionSeguridad.validarPasswordLogin(password);

        if (errPwd != null) {

            ultimoError = errPwd;

            return null;

        }

        // Remueve espacios en blanco innecesarios en los extremos del nombre de usuario
        String user = username.trim();

        // Busca al usuario correspondiente en el medio de almacenamiento configurado
        Usuario u = usuarioController.buscarPorUsername(user);

        if (u == null) {

            return null;

        }

        // Valida que el usuario se encuentre en estado activo (1) para permitir el acceso
        if (u.getEstado() != 1) {

            return null;

        }

        // Previene excepciones en caso de que el usuario no tenga una contraseña registrada
        if (u.getPassword() == null) {

            return null;

        }

        // Compara el hash almacenado con la contraseña ingresada aplicando la limpieza trim()
        return PasswordUtil.verificar(password.trim(), u.getPassword()) ? u : null;

    }

}

