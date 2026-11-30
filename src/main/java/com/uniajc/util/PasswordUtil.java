package com.uniajc.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Hash de contraseñas con SHA-512 + salt aleatorio. */
public final class PasswordUtil {

    private PasswordUtil() {}

    /** Genera un salt aleatorio de 16 bytes (32 caracteres hex). */
    public static String generarSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return aHex(bytes);
    }

    /** SHA-512(salt + password) en hexadecimal (128 caracteres). */
    public static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            return aHex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 no disponible", e);
        }
    }

    /** Compara la contraseña ingresada contra el hash guardado. */
    public static boolean verificar(String password, String salt, String hashGuardado) {
        byte[] calculado = hash(password, salt).getBytes(StandardCharsets.UTF_8);
        byte[] guardado = hashGuardado.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, guardado);
    }

    private static String aHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
