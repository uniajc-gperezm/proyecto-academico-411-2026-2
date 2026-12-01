package com.uniajc.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void hashTiene128CaracteresHex() {
        String hash = PasswordUtil.hash("clave123", PasswordUtil.generarSalt());
        assertEquals(128, hash.length());
        assertTrue(hash.matches("[0-9a-f]+"));
    }

    @Test
    void mismoSaltYMismaClaveDanMismoHash() {
        String salt = PasswordUtil.generarSalt();
        assertEquals(PasswordUtil.hash("clave123", salt), PasswordUtil.hash("clave123", salt));
    }

    @Test
    void distintoSaltDaDistintoHash() {
        assertNotEquals(PasswordUtil.hash("clave123", "aaaa"), PasswordUtil.hash("clave123", "bbbb"));
    }

    @Test
    void saltsGeneradosSonDistintos() {
        assertNotEquals(PasswordUtil.generarSalt(), PasswordUtil.generarSalt());
    }

    @Test
    void verificarAceptaClaveCorrectaYRechazaIncorrecta() {
        String salt = PasswordUtil.generarSalt();
        String hash = PasswordUtil.hash("clave123", salt);
        assertTrue(PasswordUtil.verificar("clave123", salt, hash));
        assertFalse(PasswordUtil.verificar("otraClave", salt, hash));
    }
}
