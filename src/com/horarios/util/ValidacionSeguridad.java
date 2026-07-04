package com.horarios.util;

import java.util.regex.Pattern;

/**
 * Validación de entradas sensibles (login) para reducir intentos de inyección SQL y entradas malformadas.
 * La capa DAO usa PreparedStatement; esta clase es defensa adicional en la aplicación.
 */
public final class ValidacionSeguridad {

    // Constantes de seguridad en validación de longitud
    private static final int USERNAME_MAX = 50;
    private static final int PASSWORD_MAX = 128;
    // Regexp (Expresión regular) que aprueba solo caracteres alfanuméricos y guion bajo
    private static final Pattern USERNAME_LOGIN = Pattern.compile("^[A-Za-z0-9_]+$");

    /**
     * Constructor privado para clase estática (utilitaria).
     */
    private ValidacionSeguridad() {
    }

    /**
     * @return mensaje de error o {@code null} si el username es válido
     */
    public static String validarUsernameLogin(String username) {
        // Bloque de verificaciones contra valores vacíos o nulos
        if (username == null) {
            return "Debe ingresar usuario.";
        }
        String t = username.trim();
        if (t.isEmpty()) {
            return "Debe ingresar usuario.";
        }
        // Bloque de verificación de longitud
        if (t.length() > USERNAME_MAX) {
            return "Usuario demasiado largo (máx. " + USERNAME_MAX + " caracteres).";
        }
        // Verificación mediante Regex, evitando caracteres especiales ajenos
        if (!USERNAME_LOGIN.matcher(t).matches()) {
            return "Usuario inválido.\n\nSolo letras, números y guion bajo (_).";
        }
        // Último chequeo de heurísticas de palabras clave
        if (contienePatronSqlSospechoso(t)) {
            return "Usuario inválido.\n\nCaracteres o secuencias no permitidas.";
        }
        return null;
    }

    /**
     * @return mensaje de error o {@code null} si la clave es aceptable para login
     */
    public static String validarPasswordLogin(String password) {
        if (password == null) {
            return "Debe ingresar clave.";
        }
        String t = password.trim();
        if (t.isEmpty()) {
            return "Debe ingresar clave.";
        }
        if (t.length() > PASSWORD_MAX) {
            return "Clave demasiado larga.";
        }
        // Previene envenenamiento por Null Byte que afecta componentes nativos o hashers
        if (t.indexOf('\0') >= 0) {
            return "Clave inválida.";
        }
        return null;
    }

    /**
     * Realiza un escaneo por aproximación buscando las palabras clave y marcadores más 
     * comunes asociados a vulnerabilidades clásicas de Inyección SQL.
     * * @param texto Cadena a analizar (generalmente inputs que se concatenarán directa o indirectamente).
     * @return {@code true} si contiene el patrón de peligro, {@code false} si parece limpio.
     */
    private static boolean contienePatronSqlSospechoso(String texto) {
        String lower = texto.toLowerCase();
        // Chequeos booleanos sobre sentencias lógicas y cláusulas estructuradas
        return lower.contains("'")
                || lower.contains("\"")
                || lower.contains(";")
                || lower.contains("--")
                || lower.contains("/*")
                || lower.contains("*/")
                || lower.contains(" or ")
                || lower.contains(" and ")
                || lower.contains(" union ")
                || lower.contains(" select ")
                || lower.contains(" drop ")
                || lower.contains(" insert ")
                || lower.contains(" update ")
                || lower.contains(" delete ")
                || lower.contains(" xp_");
    }
}
