package ba.wass.servis.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private static final int LOG_ROUNDS = 12;
    public static final int MIN_DUZINA = 8;

    private PasswordUtil() {
    }

    public static String hash(String lozinka) {
        if (lozinka == null || lozinka.isEmpty()) {
            throw new IllegalArgumentException("Lozinka ne smije biti prazna.");
        }
        return BCrypt.hashpw(lozinka, BCrypt.gensalt(LOG_ROUNDS));
    }

    public static boolean provjeri(String lozinka, String hash) {
        if (lozinka == null || hash == null || hash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(lozinka, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static String provjeriJacinu(String lozinka) {
        if (lozinka == null || lozinka.length() < MIN_DUZINA) {
            return "Lozinka mora imati najmanje " + MIN_DUZINA + " znakova.";
        }
        boolean slovo = lozinka.chars().anyMatch(Character::isLetter);
        boolean broj = lozinka.chars().anyMatch(Character::isDigit);
        if (!slovo || !broj) {
            return "Lozinka mora sadržavati barem jedno slovo i jedan broj.";
        }
        return null;
    }
}
