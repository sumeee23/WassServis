package ba.wass.servis.util;

import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.Uloga;

public final class Session {

    private static Korisnik korisnik;
    private static Majstor majstor;

    private Session() {
    }

    public static void prijavi(Korisnik k, Majstor m) {
        korisnik = k;
        majstor = m;
    }

    public static void odjavi() {
        korisnik = null;
        majstor = null;
    }

    public static Korisnik getKorisnik() {
        return korisnik;
    }

    public static Majstor getMajstor() {
        return majstor;
    }

    public static boolean imaUlogu(Uloga... uloge) {
        if (korisnik == null) {
            return false;
        }
        for (Uloga u : uloge) {
            if (korisnik.getUloga() == u) {
                return true;
            }
        }
        return false;
    }

    public static Integer getKorisnikId() {
        return korisnik == null ? null : korisnik.getId();
    }
}
