package ba.wass.servis.service;

import ba.wass.servis.TestDb;
import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.util.Session;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private final AuthService auth = new AuthService();

    @BeforeEach
    void setUp() {
        TestDb.novaBaza();
    }

    @AfterEach
    void tearDown() {
        Session.odjavi();
    }

    @Test
    void uspjesnaPrijavaOtvaraSesiju() {
        TestDb.korisnik("admin", "admin123", Uloga.ADMIN);
        Korisnik k = auth.prijava("admin", "admin123");
        assertEquals(Uloga.ADMIN, k.getUloga());
        assertSame(k, Session.getKorisnik());
        assertTrue(Session.imaUlogu(Uloga.ADMIN));
        assertFalse(Session.imaUlogu(Uloga.MAJSTOR));
    }

    @Test
    void majstorUSesijiImaEvidencijuMajstora() {
        Majstor m = TestDb.majstor("ahmed");
        auth.prijava("ahmed", "majstor123");
        assertNotNull(Session.getMajstor());
        assertEquals(m.getId(), Session.getMajstor().getId());
    }

    @Test
    void pogresnaLozinkaIliKorisnikImajuIstuPoruku() {
        TestDb.korisnik("admin", "admin123", Uloga.ADMIN);
        ServiceException a = assertThrows(ServiceException.class, () -> auth.prijava("admin", "pogresna1"));
        ServiceException b = assertThrows(ServiceException.class, () -> auth.prijava("nepostoji", "admin123"));
        assertEquals(a.getMessage(), b.getMessage());
        assertNull(Session.getKorisnik());
    }

    @Test
    void deaktiviranKorisnikSeNeMozePrijaviti() {
        Korisnik k = TestDb.korisnik("bivsi", "lozinka123", Uloga.DISPECER);
        k.setAktivan(false);
        new KorisnikDao().update(k);
        ServiceException e = assertThrows(ServiceException.class, () -> auth.prijava("bivsi", "lozinka123"));
        assertTrue(e.getMessage().contains("deaktiviran"));
    }

    @Test
    void promjenaLozinke() {
        Korisnik k = TestDb.korisnik("amra", "stara1234", Uloga.DISPECER);
        assertThrows(ServiceException.class, () -> auth.promijeniLozinku(k, "pogresna1", "nova12345", "nova12345"));
        assertThrows(ServiceException.class, () -> auth.promijeniLozinku(k, "stara1234", "nova12345", "druga12345"));
        assertThrows(ServiceException.class, () -> auth.promijeniLozinku(k, "stara1234", "slaba", "slaba"));

        auth.promijeniLozinku(k, "stara1234", "nova12345", "nova12345");
        assertThrows(ServiceException.class, () -> auth.prijava("amra", "stara1234"));
        assertEquals(k.getId(), auth.prijava("amra", "nova12345").getId());
    }

    @Test
    void zadnjiAdministratorSeNeMozeUklonitiNiDeaktivirati() {
        Korisnik admin = TestDb.korisnik("admin", "admin123", Uloga.ADMIN);
        Korisnik drugi = TestDb.korisnik("drugi", "drugi1234", Uloga.DISPECER);
        KorisnikService ks = new KorisnikService();
        assertThrows(ServiceException.class, () -> ks.obrisi(admin, drugi));
        admin.setAktivan(false);
        assertThrows(ServiceException.class, () -> ks.azuriraj(admin, null));
        assertThrows(ServiceException.class, () -> ks.obrisi(admin, admin), "ne moze obrisati sam sebe");
    }

    @Test
    void kreiranjeMajstoraKreiraIEvidencijuMajstora() {
        Korisnik k = new Korisnik("Emir", "Mujić", "emir", Uloga.MAJSTOR);
        Majstor m = new Majstor();
        m.setSpecijalnost("Klima uređaji");
        m.setGrad("Kakanj");
        new KorisnikService().kreiraj(k, "majstor123", m);
        auth.prijava("emir", "majstor123");
        assertEquals("Kakanj", Session.getMajstor().getGrad());
    }
}
