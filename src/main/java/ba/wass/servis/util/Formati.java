package ba.wass.servis.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formati {

    public static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy.");
    public static final DateTimeFormatter DATUM_VRIJEME = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
    public static final DateTimeFormatter VRIJEME = DateTimeFormatter.ofPattern("HH:mm");

    private static final String[] MJESECI = {"januar", "februar", "mart", "april", "maj", "juni", "juli",
            "august", "septembar", "oktobar", "novembar", "decembar"};
    private static final String[] DANI = {"ponedjeljak", "utorak", "srijeda", "četvrtak", "petak", "subota", "nedjelja"};

    private Formati() {
    }

    public static String datum(LocalDate d) {
        return d == null ? "" : DATUM.format(d);
    }

    public static String datumVrijeme(LocalDateTime dt) {
        return dt == null ? "" : DATUM_VRIJEME.format(dt);
    }

    public static String vrijeme(LocalDateTime dt) {
        return dt == null ? "" : VRIJEME.format(dt);
    }

    public static String novac(BigDecimal iznos) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.ROOT);
        s.setDecimalSeparator(',');
        s.setGroupingSeparator('.');
        DecimalFormat f = new DecimalFormat("#,##0.00", s);
        return f.format(iznos == null ? BigDecimal.ZERO : iznos.setScale(2, RoundingMode.HALF_UP)) + " KM";
    }

    public static String trajanje(Integer minuta) {
        if (minuta == null) {
            return "";
        }
        int h = minuta / 60;
        int m = minuta % 60;
        return h == 0 ? m + " min" : h + " h " + (m == 0 ? "" : m + " min");
    }

    public static String ocjena(Double o) {
        return o == null ? "–" : String.format(Locale.ROOT, "%.2f", o).replace('.', ',');
    }

    public static String mjesec(YearMonth m) {
        return MJESECI[m.getMonthValue() - 1] + " " + m.getYear() + ".";
    }

    public static String mjesecKratko(YearMonth m) {
        String naziv = MJESECI[m.getMonthValue() - 1];
        return naziv.substring(0, 3) + " " + String.valueOf(m.getYear()).substring(2);
    }

    public static String danUSedmici(LocalDate d) {
        return DANI[d.getDayOfWeek().getValue() - 1];
    }
}
