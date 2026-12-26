package ba.wass.servis.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashNijeIstiKaoLozinkaIProvjeraProlazi() {
        String hash = PasswordUtil.hash("tajna1234");
        assertNotEquals("tajna1234", hash);
        assertTrue(hash.startsWith("$2a$"), "BCrypt hash");
        assertTrue(PasswordUtil.provjeri("tajna1234", hash));
    }

    @Test
    void pogresnaLozinkaNijePrihvacena() {
        String hash = PasswordUtil.hash("tajna1234");
        assertFalse(PasswordUtil.provjeri("tajna12345", hash));
        assertFalse(PasswordUtil.provjeri("", hash));
        assertFalse(PasswordUtil.provjeri(null, hash));
    }

    @Test
    void istaLozinkaDajeRazliciteHasheve() {
        assertNotEquals(PasswordUtil.hash("lozinka99"), PasswordUtil.hash("lozinka99"));
    }

    @Test
    void neispravanHashNeBacaIzuzetak() {
        assertFalse(PasswordUtil.provjeri("lozinka99", "nije-bcrypt"));
        assertFalse(PasswordUtil.provjeri("lozinka99", null));
    }

    @Test
    void jacinaLozinke() {
        assertNotNull(PasswordUtil.provjeriJacinu("kratka1"));
        assertNotNull(PasswordUtil.provjeriJacinu("samoslova"));
        assertNotNull(PasswordUtil.provjeriJacinu("12345678"));
        assertNull(PasswordUtil.provjeriJacinu("dobra1234"));
    }

    @Test
    void praznaLozinkaSeNeMozeHashirati() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash(""));
    }
}
