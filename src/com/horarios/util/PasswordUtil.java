package com.horarios.util;



import java.nio.charset.StandardCharsets;

import java.security.MessageDigest;

import java.security.NoSuchAlgorithmException;

import java.security.SecureRandom;

import java.util.Base64;



/**

 * Hash de contraseñas (SHA-256 + salt) sin librerías externas.

 * Formato almacenado: {@code base64(salt)}:{@code base64(hash)}.

 */

public final class PasswordUtil {



    /** Tamaño en bytes asignado para la generación de la sal aleatoria de seguridad. */
    private static final int SALT_BYTES = 16;



    /**
     * Constructor privado para imposibilitar la instanciación física de una clase utilitaria estática.
     */
    private PasswordUtil() {

    }



    /**
     * Genera una huella criptográfica (hash) segura a partir de una contraseña en texto plano.
     * Produce una sal criptográficamente fuerte mediante {@link SecureRandom}, concatenándola con los bytes 
     * de la clave antes de someterla a la función de dispersión SHA-256.
     *
     * @param passwordPlano La secuencia de caracteres de la clave en texto limpio.
     * @return Cadena formateada de almacenamiento {@code base64(salt):base64(hash)}, o null si la entrada es nula.
     */
    public static String hashPassword(String passwordPlano) {

        if (passwordPlano == null) {

            return null;

        }

        byte[] salt = new byte[SALT_BYTES];

        new SecureRandom().nextBytes(salt);

        byte[] hash = sha256(concat(salt, passwordPlano.getBytes(StandardCharsets.UTF_8)));

        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);

    }



    /**
     * Evalúa heurísticamente si una cadena de texto ya presenta la estructura y delimitadores 
     * propios del formato hasheado del sistema.
     *
     * @param almacenado Cadena de texto a auditar.
     * @return true si contiene el delimitador de segmentos (:), false en caso contrario o si es nula.
     */
    public static boolean esAlmacenadoHasheado(String almacenado) {

        if (almacenado == null || !almacenado.contains(":")) {

            return false;

        }

        String[] partes = almacenado.split(":", 2);

        return partes.length == 2 && partes[0].length() >= 16 && partes[1].length() >= 16;

    }



    /**
     * Realiza la verificación biunívoca de una contraseña en texto plano contra una firma almacenada en la base de datos.
     * Extrae de forma segura la sal original del registro guardado, recalcula el hash SHA-256 sobre la entrada provista 
     * y efectúa una comparación en tiempo constante mediante {@link MessageDigest#isEqual(byte[], byte[])} para prevenir 
     * vulnerabilidades por ataques de temporización (Timing Attacks).
     *
     * @param passwordPlano Clave en texto plano introducida por el usuario en el login.
     * @param almacenado Firma criptográfica registrada previamente en el repositorio de datos.
     * @return true si las firmas coinciden plenamente; false si difieren o si alguna entrada es inválida o no está hasheada.
     */
    public static boolean verificar(String passwordPlano, String almacenado) {

        if (passwordPlano == null || almacenado == null) {

            return false;

        }

        if (!esAlmacenadoHasheado(almacenado)) {

            return false;

        }

        String[] partes = almacenado.split(":", 2);

        byte[] salt = Base64.getDecoder().decode(partes[0]);

        byte[] esperado = Base64.getDecoder().decode(partes[1]);

        byte[] calculado = sha256(concat(salt, passwordPlano.getBytes(StandardCharsets.UTF_8)));

        return MessageDigest.isEqual(esperado, calculado);

    }



    /** Hashea texto plano; si ya está hasheado, lo devuelve sin cambios. */

    public static String normalizarParaAlmacenar(String password) {

        if (password == null || password.isEmpty()) {

            return password;

        }

        if (esAlmacenadoHasheado(password)) {

            return password;

        }

        return hashPassword(password);

    }



    /**
     * Ejecuta de forma interna el algoritmo de dispersión SHA-256 sobre un arreglo de bytes.
     * Encapsula el manejo de excepciones de configuración de seguridad del entorno de ejecución.
     *
     * @param input Secuencia binaria de entrada a procesar.
     * @return Arreglo de bytes que representa la digestión criptográfica resultante.
     * @throws IllegalStateException Si el algoritmo SHA-256 no se encuentra soportado o instalado en el entorno.
     */
    private static byte[] sha256(byte[] input) {

        try {

            return MessageDigest.getInstance("SHA-256").digest(input);

        } catch (NoSuchAlgorithmException ex) {

            throw new IllegalStateException("SHA-256 no disponible", ex);

        }

    }



    /**
     * Consolida dos arreglos de bytes independientes en un único bloque contiguo de memoria binaria.
     *
     * @param a Primer arreglo de bytes.
     * @param b Segundo arreglo de bytes.
     * @return Un nuevo arreglo binario compuesto por la fusión secuencial de los elementos de 'a' y 'b'.
     */
    private static byte[] concat(byte[] a, byte[] b) {

        byte[] r = new byte[a.length + b.length];

        System.arraycopy(a, 0, r, 0, a.length);

        System.arraycopy(b, 0, r, a.length, b.length);

        return r;

    }

}

