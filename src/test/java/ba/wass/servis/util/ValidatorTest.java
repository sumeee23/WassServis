package ba.wass.servis.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"ana@wass.ba", "ime.prezime+servis@mail.example.com"})
    void ispravniEmailovi(String email) {
        assertTrue(Validator.isEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana@", "ana.wass.ba", "@wass.ba", "ana@wass"})
    void neispravniEmailovi(String email) {
        assertFalse(Validator.isEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"061 123 456", "+387 61 123 456", "032/123-456"})
    void ispravniTelefoni(String tel) {
        assertTrue(Validator.isTelefon(tel));
    }

    @Test
    void skupljaSveGreske() {
        Validator v = new Validator()
                .obavezno("", "Ime")
                .obavezno((Object) null, "Uloga")
                .email("pogresno", "E-mail")
                .cijeliBroj("-1", 0, "Stanje");
        assertFalse(v.isValid());
        assertEquals(4, v.getGreske().size());
        assertTrue(v.poruka().contains("Ime je obavezno"));
    }

    @Test
    void opcionaPoljaSeNeProvjeravajuAkoSuPrazna() {
        Validator v = new Validator().email(null, "E-mail").telefon("", "Telefon").decimalniBroj(" ", "Cijena");
        assertTrue(v.isValid());
    }

    @Test
    void decimalniBrojPrihvataZarez() {
        assertEquals(new BigDecimal("45.50"), Validator.parseDecimal("45,50"));
        assertEquals(new BigDecimal("1200.5"), Validator.parseDecimal("1 200.5"));
        assertNull(Validator.parseDecimal("abc"));
    }

    @Test
    void korisnickoImeBezRazmaka() {
        assertFalse(new Validator().korisnickoIme("ime prezime").isValid());
        assertTrue(new Validator().korisnickoIme("ime.prezime").isValid());
    }
}
