package ba.wass.servis.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    private static final LocalDate DANAS = LocalDate.of(2026, 12, 10);

    @Test
    void dozvoljeniPrelaziStatusa() {
        assertTrue(StatusNaloga.NOVI.mozePreciU(StatusNaloga.DODIJELJEN));
        assertTrue(StatusNaloga.DODIJELJEN.mozePreciU(StatusNaloga.U_RADU));
        assertTrue(StatusNaloga.U_RADU.mozePreciU(StatusNaloga.ZAVRSEN));
        assertTrue(StatusNaloga.NOVI.mozePreciU(StatusNaloga.OTKAZAN));
    }

    @Test
    void nedozvoljeniPrelaziStatusa() {
        assertFalse(StatusNaloga.NOVI.mozePreciU(StatusNaloga.ZAVRSEN), "nalog se ne zavrsava bez majstora");
        assertFalse(StatusNaloga.ZAVRSEN.mozePreciU(StatusNaloga.U_RADU), "zavrsen nalog je zakljucan");
        assertFalse(StatusNaloga.OTKAZAN.mozePreciU(StatusNaloga.NOVI));
        assertFalse(StatusNaloga.ZAVRSEN.isOtvoren());
        assertTrue(StatusNaloga.U_RADU.isOtvoren());
    }

    @Test
    void garancijaUredjaja() {
        Uredjaj u = new Uredjaj();
        u.setGarancijaDo(DANAS.plusDays(10));
        assertTrue(u.isPodGarancijom(DANAS));
        assertTrue(u.garancijaIsticeZa(30, DANAS));
        assertEquals("Ističe uskoro", u.statusGarancije(DANAS));

        u.setGarancijaDo(DANAS.plusYears(2));
        assertFalse(u.garancijaIsticeZa(30, DANAS));
        assertEquals("Važeća", u.statusGarancije(DANAS));

        u.setGarancijaDo(DANAS.minusDays(1));
        assertFalse(u.isPodGarancijom(DANAS));
        assertEquals("Istekla", u.statusGarancije(DANAS));

        u.setGarancijaDo(DANAS);
        assertTrue(u.isPodGarancijom(DANAS), "zadnji dan garancije je jos pod garancijom");

        u.setGarancijaDo(null);
        assertEquals("Bez garancije", u.statusGarancije(DANAS));
    }

    @Test
    void dioIspodMinimumaIVrijednost() {
        Dio d = new Dio();
        d.setCijena(new BigDecimal("12.50"));
        d.setKolicina(3);
        d.setMinZaliha(5);
        assertTrue(d.isIspodMinimuma());
        assertEquals(new BigDecimal("37.50"), d.getVrijednostZalihe());
        d.setKolicina(5);
        assertFalse(d.isIspodMinimuma());
    }

    @Test
    void brojNalogaIIznosStavke() {
        RadniNalog n = new RadniNalog();
        n.setId(42);
        assertEquals("RN-00042", n.getBroj());

        UtroseniDio u = new UtroseniDio();
        u.setCijena(new BigDecimal("18.50"));
        u.setKolicina(2);
        assertEquals(new BigDecimal("37.00"), u.getIznos());
    }
}
