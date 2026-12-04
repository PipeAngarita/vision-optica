package com.magmasoft.vision.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Utilidad de cifrado de contraseñas.
 *
 * Mecanismo de seguridad: las contraseñas NUNCA se almacenan en texto plano.
 * Se genera una sal (salt) aleatoria por usuario y se almacena el hash
 * SHA-256 de (salt + clave). La comparacion se hace en tiempo constante
 * para mitigar ataques de temporizacion.
 *
 * Capa: Seguridad (transversal).
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public final class GestorClaves {

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final String ALGORITMO = "SHA-256";

    private GestorClaves() {
        // Clase utilitaria: no instanciable
    }

    /**
     * Genera una sal aleatoria de 16 bytes, representada en hexadecimal (32 caracteres).
     */
    public static String generarSalt() {
        byte[] bytes = new byte[16];
        ALEATORIO.nextBytes(bytes);
        return aHexadecimal(bytes);
    }

    /**
     * Calcula el hash SHA-256 de la combinacion (salt + clave).
     *
     * @param clave contraseña en texto plano
     * @param salt  sal asociada al usuario
     * @return hash en hexadecimal (64 caracteres)
     */
    public static String calcularHash(String clave, String salt) {
        if (clave == null || salt == null) {
            throw new IllegalArgumentException("La clave y la sal no pueden ser nulas");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            byte[] hash = digest.digest((salt + clave).getBytes(StandardCharsets.UTF_8));
            return aHexadecimal(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo " + ALGORITMO + " no disponible", e);
        }
    }

    /**
     * Verifica una clave en texto plano contra el hash almacenado.
     * La comparacion recorre siempre la cadena completa (tiempo constante).
     *
     * @param claveIngresada clave escrita por el usuario
     * @param salt           sal almacenada
     * @param hashEsperado   hash almacenado en la base de datos
     * @return true si la clave coincide
     */
    public static boolean verificar(String claveIngresada, String salt, String hashEsperado) {
        if (claveIngresada == null || salt == null || hashEsperado == null) {
            return false;
        }
        String hashCalculado = calcularHash(claveIngresada, salt);
        return comparacionSegura(hashCalculado, hashEsperado);
    }

    /** Comparacion en tiempo constante, resistente a ataques de temporizacion. */
    private static boolean comparacionSegura(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int diferencia = 0;
        for (int i = 0; i < a.length(); i++) {
            diferencia |= a.charAt(i) ^ b.charAt(i);
        }
        return diferencia == 0;
    }

    /** Convierte un arreglo de bytes a su representacion hexadecimal. */
    private static String aHexadecimal(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
