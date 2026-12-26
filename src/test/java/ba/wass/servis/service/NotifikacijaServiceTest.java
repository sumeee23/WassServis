package ba.wass.servis.service;

import ba.wass.servis.TestDb;
import ba.wass.servis.dao.NotifikacijaDao;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.TipNotifikacije;
import ba.wass.servis.model.Uloga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class NotifikacijaServiceTest {

    private final NotifikacijaService service = new NotifikacijaService();
    private final NotifikacijaDao dao = new NotifikacijaDao();
    private Korisnik dispecer;
    private Korisnik majstor;

    @BeforeEach
    void setUp() {
        TestDb.novaBaza();
        dispecer = TestDb.korisnik("dispecer", "dispecer123", Uloga.DISPECER);
        majstor = TestDb.korisnik("ahmed", "majstor123", Uloga.MAJSTOR);
    }

    @Test
    void garancijaPredIstekomSeJavljaSamoJednom() {
        LocalDate danas = LocalDate.of(2026, 12, 10);
        Kupac k = TestDb.kupac("Adnan", "Zenica");
        TestDb.uredjaj(k, "SN-ISTICE", danas.plusDays(15));
        TestDb.uredjaj(k, "SN-VAZI", danas.plusYears(2));
        TestDb.uredjaj(k, "SN-ISTEKLA", danas.minusDays(3));

        assertEquals(1, service.provjeriGarancije(danas));
        assertEquals(0, service.provjeriGarancije(danas), "ista garancija se ne javlja ponovo");

        var notif = dao.findZaKorisnika(dispecer, true);
        assertEquals(1, notif.size());
        assertEquals(TipNotifikacije.GARANCIJA, notif.getFirst().getTip());
        assertTrue(notif.getFirst().getPoruka().contains("SN-ISTICE"));
        assertEquals(0, dao.countNeprocitane(majstor), "majstor ne dobija obavjestenja za dispecera");
    }

    @Test
    void notifikacijaZaKorisnikaIOznacavanjeProcitanih() {
        service.obavijestiKorisnika(majstor.getId(), TipNotifikacije.NOVI_NALOG, "Novi nalog RN-00001");
        service.obavijestiKorisnika(majstor.getId(), TipNotifikacije.NOVI_NALOG, "Novi nalog RN-00002");
        assertEquals(2, dao.countNeprocitane(majstor));
        assertEquals(0, dao.countNeprocitane(dispecer));

        int prva = dao.findZaKorisnika(majstor, true).getLast().getId();
        dao.oznaciProcitanu(prva);
        assertEquals(1, dao.countNeprocitane(majstor));
        dao.oznaciSveProcitane(majstor);
        assertEquals(0, dao.countNeprocitane(majstor));
        assertEquals(2, dao.findZaKorisnika(majstor, false).size());
    }

    @Test
    void niskaZalihaIdeDispeceruIAdministratoru() {
        Korisnik admin = TestDb.korisnik("admin", "admin123", Uloga.ADMIN);
        TestDb.dio("SE-003", 1, 2, "54.00");
        LocalDate danas = LocalDate.now();
        assertEquals(1, service.provjeriSveZalihe(danas));
        service.provjeriSveZalihe(danas);
        assertEquals(1, dao.countNeprocitane(dispecer));
        assertEquals(1, dao.countNeprocitane(admin));
    }
}
