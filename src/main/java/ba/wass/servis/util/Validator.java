package ba.wass.servis.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFON = Pattern.compile("^\\+?[0-9 /()-]{6,20}$");
    private static final Pattern KORISNICKO_IME = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");

    private final List<String> greske = new ArrayList<>();

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s.trim()).matches();
    }

    public static boolean isTelefon(String s) {
        return s != null && TELEFON.matcher(s.trim()).matches();
    }

    public static BigDecimal parseDecimal(String s) {
        if (isBlank(s)) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(" ", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseInt(String s) {
        if (isBlank(s)) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Validator obavezno(String vrijednost, String polje) {
        if (isBlank(vrijednost)) {
            greske.add(polje + " je obavezno polje.");
        }
        return this;
    }

    public Validator obavezno(Object vrijednost, String polje) {
        if (vrijednost == null) {
            greske.add(polje + " je obavezno polje.");
        }
        return this;
    }

    public Validator maxDuzina(String vrijednost, int max, String polje) {
        if (vrijednost != null && vrijednost.length() > max) {
            greske.add(polje + " može imati najviše " + max + " znakova.");
        }
        return this;
    }

    public Validator email(String vrijednost, String polje) {
        if (!isBlank(vrijednost) && !isEmail(vrijednost)) {
            greske.add(polje + " nije ispravna e-mail adresa.");
        }
        return this;
    }

    public Validator telefon(String vrijednost, String polje) {
        if (!isBlank(vrijednost) && !isTelefon(vrijednost)) {
            greske.add(polje + " nije ispravan broj telefona.");
        }
        return this;
    }

    public Validator korisnickoIme(String vrijednost) {
        if (!isBlank(vrijednost) && !KORISNICKO_IME.matcher(vrijednost).matches()) {
            greske.add("Korisničko ime smije sadržavati samo slova, brojeve, tačku, crticu i donju crtu (3–50 znakova).");
        }
        return this;
    }

    public Validator cijeliBroj(String vrijednost, int min, String polje) {
        if (!isBlank(vrijednost)) {
            Integer broj = parseInt(vrijednost);
            if (broj == null || broj < min) {
                greske.add(polje + " mora biti cijeli broj veći ili jednak " + min + ".");
            }
        }
        return this;
    }

    public Validator decimalniBroj(String vrijednost, String polje) {
        if (!isBlank(vrijednost)) {
            BigDecimal broj = parseDecimal(vrijednost);
            if (broj == null || broj.signum() < 0) {
                greske.add(polje + " mora biti pozitivan broj.");
            }
        }
        return this;
    }

    public Validator uslov(boolean ispravno, String poruka) {
        if (!ispravno) {
            greske.add(poruka);
        }
        return this;
    }

    public boolean isValid() {
        return greske.isEmpty();
    }

    public List<String> getGreske() {
        return List.copyOf(greske);
    }

    public String poruka() {
        return String.join("\n", greske);
    }
}
