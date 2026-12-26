package ba.wass.servis.service;

import ba.wass.servis.TestDb;
import ba.wass.servis.dao.DioDao;
import ba.wass.servis.dao.NotifikacijaDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UtroseniDioDao;
import ba.wass.servis.model.Dio;
import ba.wass.servis.model.Hitnost;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.model.TipNaloga;
import ba.wass.servis.model.TipNotifikacije;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.model.UtroseniDio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NalogServiceTest {

    private final NalogService service = new NalogService();
    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private final DioDao dioDao = new DioDao();
    private Korisnik dispecer;
    private Majstor majstor;
    private Kupac kupac;

    @BeforeEach
    void setUp() {
        TestDb.novaBaza();
        dispecer = TestDb.korisnik("dispecer", "dispecer123", Uloga.DISPECER);
        majstor = TestDb.majstor("ahmed");
        kupac = TestDb.kupac("Adnan", "Zenica");
    }

    private RadniNalog noviNalog(boolean saMajstorom) {
        RadniNalog n = new RadniNalog();
        n.setKupacId(kupac.getId());
        n.setTip(TipNaloga.KVAR);
        n.setHitnost(Hitnost.VISOKA);
        n.setOpis("Uređaj ne grije");
        if (saMajstorom) {
            n.setMajstorId(majstor.getId());
            n.setTermin(LocalDate.now().plusDays(1).atTime(10, 0));
        }
        return service.kreiraj(n, dispecer.getId());
    }

    @Test
    void nalogBezMajstoraJeNovi() {
        RadniNalog n = noviNalog(false);
        assertEquals(StatusNaloga.NOVI, nalogDao.findById(n.getId()).orElseThrow().getStatus());
    }

    @Test
    void nalogSaMajstoromJeDodijeljenIMajstorDobijaNotifikaciju() {
        RadniNalog n = noviNalog(true);
        assertEquals(StatusNaloga.DODIJELJEN, nalogDao.findById(n.getId()).orElseThrow().getStatus());

        Korisnik majstorKorisnik = new ba.wass.servis.dao.KorisnikDao().findById(majstor.getKorisnikId()).orElseThrow();
        var notifikacije = new NotifikacijaDao().findZaKorisnika(majstorKorisnik, true);
        assertEquals(1, notifikacije.size());
        assertEquals(TipNotifikacije.NOVI_NALOG, notifikacije.getFirst().getTip());
        assertTrue(notifikacije.getFirst().getPoruka().contains(n.getBroj()));
    }

    @Test
    void dodjelaBezTerminaNijeDozvoljena() {
        RadniNalog n = new RadniNalog();
        n.setKupacId(kupac.getId());
        n.setOpis("Kvar");
        n.setMajstorId(majstor.getId());
        assertThrows(ServiceException.class, () -> service.kreiraj(n, dispecer.getId()));
    }

    @Test
    void obaveznaPoljaNaloga() {
        RadniNalog n = new RadniNalog();
        ServiceException e = assertThrows(ServiceException.class, () -> service.kreiraj(n, dispecer.getId()));
        assertTrue(e.getMessage().contains("Kupac"));
        assertTrue(e.getMessage().contains("Opis problema"));
    }

    @Test
    void zavrsetakSkidaDijeloveSaSkladistaIObavjestavaONiskojZalihi() {
        Dio senzor = TestDb.dio("SE-001", 5, 4, "16.00");
        Dio plin = TestDb.dio("RA-001", 10, 2, "38.00");
        RadniNalog n = noviNalog(true);
        service.promijeniStatus(n.getId(), StatusNaloga.U_RADU);

        service.zavrsi(n.getId(), "Zamijenjen senzor, dopunjen plin.", 90,
                List.of(new UtroseniDio(senzor, 2), new UtroseniDio(plin, 1)));

        RadniNalog zavrsen = nalogDao.findById(n.getId()).orElseThrow();
        assertEquals(StatusNaloga.ZAVRSEN, zavrsen.getStatus());
        assertEquals(90, zavrsen.getTrajanjeMin());
        assertNotNull(zavrsen.getZavrseno());
        assertNotNull(zavrsen.getZapoceto());

        assertEquals(3, dioDao.findById(senzor.getId()).orElseThrow().getKolicina());
        assertEquals(9, dioDao.findById(plin.getId()).orElseThrow().getKolicina());
        List<UtroseniDio> utroseno = new UtroseniDioDao().findByNalog(n.getId());
        assertEquals(2, utroseno.size());
        assertEquals(0, utroseno.getFirst().getCijena().compareTo(senzor.getCijena()), "cijena se pamti u trenutku utroska");

        var notif = new NotifikacijaDao().findZaKorisnika(dispecer, true);
        assertTrue(notif.stream().anyMatch(x -> x.getTip() == TipNotifikacije.NISKA_ZALIHA && x.getPoruka().contains("SE-001")));
    }

    @Test
    void nedovoljnoNaStanjuPonistavaCijeluTransakciju() {
        Dio ima = TestDb.dio("HI-004", 20, 5, "22.00");
        Dio nema = TestDb.dio("EL-001", 1, 1, "420.00");
        RadniNalog n = noviNalog(true);

        ServiceException e = assertThrows(ServiceException.class, () -> service.zavrsi(n.getId(), "Pokušaj", 60,
                List.of(new UtroseniDio(ima, 3), new UtroseniDio(nema, 2))));
        assertTrue(e.getMessage().contains("Nema dovoljno na stanju"));

        assertEquals(20, dioDao.findById(ima.getId()).orElseThrow().getKolicina());
        assertEquals(1, dioDao.findById(nema.getId()).orElseThrow().getKolicina());
        assertTrue(new UtroseniDioDao().findByNalog(n.getId()).isEmpty());
        assertEquals(StatusNaloga.DODIJELJEN, nalogDao.findById(n.getId()).orElseThrow().getStatus());
    }

    @Test
    void istiDioUViseStavkiSeSabira() {
        Dio d = TestDb.dio("PO-001", 3, 0, "1.50");
        RadniNalog n = noviNalog(true);
        assertThrows(ServiceException.class, () -> service.zavrsi(n.getId(), "Teflon", 30,
                List.of(new UtroseniDio(d, 2), new UtroseniDio(d, 2))));
        assertEquals(3, dioDao.findById(d.getId()).orElseThrow().getKolicina());
    }

    @Test
    void nedozvoljenaPromjenaStatusa() {
        RadniNalog n = noviNalog(false);
        assertThrows(ServiceException.class, () -> service.promijeniStatus(n.getId(), StatusNaloga.U_RADU));
        assertThrows(ServiceException.class, () -> service.zavrsi(n.getId(), "Izvještaj", 30, List.of()));
    }

    @Test
    void zavrsenNalogSeNeMozeMijenjati() {
        RadniNalog n = noviNalog(true);
        service.zavrsi(n.getId(), "Urađeno", 45, List.of());
        RadniNalog izBaze = nalogDao.findById(n.getId()).orElseThrow();
        izBaze.setOpis("Promjena");
        assertThrows(ServiceException.class, () -> service.azuriraj(izBaze));
        assertThrows(ServiceException.class, () -> service.otkazi(n.getId()));
    }

    @Test
    void ocjenaSamoZaZavrsenNalogIUOpsegu() {
        RadniNalog n = noviNalog(true);
        assertThrows(ServiceException.class, () -> service.ocijeni(n.getId(), 5, "Odlično"));
        service.zavrsi(n.getId(), "Urađeno", 45, List.of());
        assertThrows(ServiceException.class, () -> service.ocijeni(n.getId(), 6, null));
        service.ocijeni(n.getId(), 4, "  Zadovoljan  ");
        RadniNalog ocijenjen = nalogDao.findById(n.getId()).orElseThrow();
        assertEquals(4, ocijenjen.getOcjena());
        assertEquals("Zadovoljan", ocijenjen.getKomentarKupca());
    }

    @Test
    void uklanjanjeMajstoraVracaNalogUNovi() {
        RadniNalog n = noviNalog(true);
        RadniNalog izBaze = nalogDao.findById(n.getId()).orElseThrow();
        izBaze.setMajstorId(null);
        service.azuriraj(izBaze);
        assertEquals(StatusNaloga.NOVI, nalogDao.findById(n.getId()).orElseThrow().getStatus());
    }
}
