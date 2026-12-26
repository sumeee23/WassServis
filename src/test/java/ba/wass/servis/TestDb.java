package ba.wass.servis;

import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.dao.KupacDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.dao.DioDao;
import ba.wass.servis.model.Dio;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.util.Database;
import ba.wass.servis.util.PasswordUtil;
import ba.wass.servis.util.SqlScriptRunner;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestDb {

    private static final AtomicInteger BROJAC = new AtomicInteger();

    private TestDb() {
    }

    public static void novaBaza() {
        String url = "jdbc:h2:mem:wass" + BROJAC.incrementAndGet()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
        Database.configure(url, "sa", "");
        try (Connection c = Database.getConnection()) {
            SqlScriptRunner.runResource(c, "/db/schema.sql");
        } catch (Exception e) {
            throw new IllegalStateException("Testna baza nije kreirana", e);
        }
    }

    public static Korisnik korisnik(String user, String lozinka, Uloga uloga) {
        Korisnik k = new Korisnik("Test", user, user, uloga);
        k.setLozinkaHash(PasswordUtil.hash(lozinka));
        new KorisnikDao().insert(k);
        return k;
    }

    public static Majstor majstor(String user) {
        Korisnik k = korisnik(user, "majstor123", Uloga.MAJSTOR);
        Majstor m = new Majstor();
        m.setKorisnikId(k.getId());
        m.setSpecijalnost("Toplotne pumpe");
        m.setGrad("Zenica");
        new MajstorDao().insert(m);
        return m;
    }

    public static Kupac kupac(String ime, String grad) {
        Kupac k = new Kupac();
        k.setIme(ime);
        k.setPrezime("Kupčević");
        k.setTelefon("061 123 456");
        k.setAdresa("Ulica 1");
        k.setGrad(grad);
        new KupacDao().insert(k);
        return k;
    }

    public static Uredjaj uredjaj(Kupac k, String sn, LocalDate garancijaDo) {
        Uredjaj u = new Uredjaj();
        u.setKupacId(k.getId());
        u.setVrsta("Toplotna pumpa");
        u.setProizvodjac("Daikin");
        u.setModel("Altherma");
        u.setSerijskiBroj(sn);
        u.setDatumUgradnje(LocalDate.now().minusYears(1));
        u.setGarancijaDo(garancijaDo);
        new UredjajDao().insert(u);
        return u;
    }

    public static Dio dio(String sifra, int kolicina, int min, String cijena) {
        Dio d = new Dio();
        d.setSifra(sifra);
        d.setNaziv("Dio " + sifra);
        d.setCijena(new BigDecimal(cijena));
        d.setKolicina(kolicina);
        d.setMinZaliha(min);
        new DioDao().insert(d);
        return d;
    }
}
