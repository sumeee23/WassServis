package ba.wass.servis.dao;

import ba.wass.servis.TestDb;
import ba.wass.servis.model.Dio;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.model.TipNaloga;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.model.Uredjaj;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DaoTest {

    @BeforeEach
    void setUp() {
        TestDb.novaBaza();
    }

    @Test
    void korisnikCrud() {
        KorisnikDao dao = new KorisnikDao();
        Korisnik k = TestDb.korisnik("amra", "lozinka123", Uloga.DISPECER);
        assertTrue(k.getId() > 0);

        Korisnik izBaze = dao.findByKorisnickoIme("amra").orElseThrow();
        assertEquals(Uloga.DISPECER, izBaze.getUloga());
        assertTrue(izBaze.isAktivan());
        assertNotNull(izBaze.getKreiran());

        izBaze.setEmail("amra@wass.ba");
        izBaze.setAktivan(false);
        dao.update(izBaze);
        Korisnik izmijenjen = dao.findById(k.getId()).orElseThrow();
        assertEquals("amra@wass.ba", izmijenjen.getEmail());
        assertFalse(izmijenjen.isAktivan());
        assertEquals(k.getLozinkaHash(), izmijenjen.getLozinkaHash(), "update ne smije mijenjati lozinku");

        assertTrue(dao.postojiKorisnickoIme("amra", 0));
        assertFalse(dao.postojiKorisnickoIme("amra", k.getId()));

        dao.delete(k.getId());
        assertTrue(dao.findById(k.getId()).isEmpty());
    }

    @Test
    void jedinstvenoKorisnickoIme() {
        TestDb.korisnik("ahmed", "lozinka123", Uloga.MAJSTOR);
        DaoException e = assertThrows(DaoException.class, () -> TestDb.korisnik("ahmed", "lozinka123", Uloga.ADMIN));
        assertTrue(e.getMessage().contains("već postoji"));
    }

    @Test
    void pretragaKupacaIUredjaja() {
        Kupac adnan = TestDb.kupac("Adnan", "Zenica");
        TestDb.kupac("Lejla", "Sarajevo");
        TestDb.uredjaj(adnan, "DAI-1001", LocalDate.now().plusYears(1));

        KupacDao kupacDao = new KupacDao();
        assertEquals(1, kupacDao.search("adn").size());
        assertEquals(1, kupacDao.search("sarajevo").size());
        assertEquals(2, kupacDao.search("kupčević").size());

        UredjajDao uredjajDao = new UredjajDao();
        List<Uredjaj> poSn = uredjajDao.search("dai-10");
        assertEquals(1, poSn.size());
        assertEquals("Adnan Kupčević", poSn.getFirst().getKupacNaziv());
        assertTrue(uredjajDao.postojiSerijskiBroj("DAI-1001", 0));
    }

    @Test
    void zalihaSeNeMozeSpustitiIspodNule() {
        DioDao dao = new DioDao();
        Dio d = TestDb.dio("EL-001", 3, 2, "10.00");

        assertTrue(dao.smanjiZalihu(d.getId(), 2));
        assertEquals(1, dao.findById(d.getId()).orElseThrow().getKolicina());
        assertFalse(dao.smanjiZalihu(d.getId(), 2), "nema dovoljno na stanju");
        assertEquals(1, dao.findById(d.getId()).orElseThrow().getKolicina());

        assertEquals(1, dao.findIspodMinimuma().size());
        dao.povecajZalihu(d.getId(), 10);
        assertTrue(dao.findIspodMinimuma().isEmpty());
    }

    @Test
    void naloziFilterIRaspored() {
        Kupac k = TestDb.kupac("Adnan", "Zenica");
        var m = TestDb.majstor("ahmed");
        RadniNalogDao dao = new RadniNalogDao();
        LocalDateTime sutra = LocalDate.now().plusDays(1).atTime(9, 0);

        RadniNalog n = new RadniNalog();
        n.setKupacId(k.getId());
        n.setTip(TipNaloga.KVAR);
        n.setOpis("Ne grije");
        n.setStatus(StatusNaloga.DODIJELJEN);
        n.setMajstorId(m.getId());
        n.setTermin(sutra);
        dao.insert(n);

        RadniNalog izBaze = dao.findById(n.getId()).orElseThrow();
        assertEquals("Adnan Kupčević", izBaze.getKupacNaziv());
        assertEquals("Test ahmed", izBaze.getMajstorNaziv());
        assertEquals(sutra, izBaze.getTermin());

        assertEquals(1, dao.findZaMajstoraNaDan(m.getId(), sutra.toLocalDate()).size());
        assertEquals(0, dao.findZaMajstoraNaDan(m.getId(), LocalDate.now()).size());
        assertEquals(1, dao.findRaspored(LocalDate.now(), LocalDate.now().plusDays(7)).size());
        assertEquals(1, dao.find(new RadniNalogDao.Filter("ne grije", null, null, null, null, true)).size());
        assertEquals(1, dao.find(new RadniNalogDao.Filter(n.getBroj(), null, null, null, null, false)).size());
        assertEquals(0, dao.find(new RadniNalogDao.Filter(null, StatusNaloga.ZAVRSEN, null, null, null, false)).size());
    }

    @Test
    void brojNalogaSeParsiraIzRazlicitihOblika() {
        assertEquals(42, RadniNalogDao.parseBrojNaloga("RN-00042"));
        assertEquals(42, RadniNalogDao.parseBrojNaloga("rn42"));
        assertEquals(7, RadniNalogDao.parseBrojNaloga("7"));
        assertNull(RadniNalogDao.parseBrojNaloga("Zenica"));
    }

    @Test
    void kupacSNalozimaSeNeMozeObrisati() {
        Kupac k = TestDb.kupac("Adnan", "Zenica");
        RadniNalog n = new RadniNalog();
        n.setKupacId(k.getId());
        n.setOpis("Servis");
        new RadniNalogDao().insert(n);
        DaoException e = assertThrows(DaoException.class, () -> new KupacDao().delete(k.getId()));
        assertTrue(e.getMessage().contains("koriste drugi podaci"));
    }
}
