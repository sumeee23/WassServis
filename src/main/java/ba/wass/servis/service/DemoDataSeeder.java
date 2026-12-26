package ba.wass.servis.service;

import ba.wass.servis.dao.DioDao;
import ba.wass.servis.dao.KategorijaDao;
import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.dao.KupacDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.dao.UtroseniDioDao;
import ba.wass.servis.model.Dio;
import ba.wass.servis.model.Hitnost;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Kupac;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.model.TipNaloga;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.model.UtroseniDio;
import ba.wass.servis.util.Database;
import ba.wass.servis.util.PasswordUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DemoDataSeeder {

    private final KorisnikDao korisnikDao = new KorisnikDao();
    private final MajstorDao majstorDao = new MajstorDao();
    private final KupacDao kupacDao = new KupacDao();
    private final UredjajDao uredjajDao = new UredjajDao();
    private final KategorijaDao kategorijaDao = new KategorijaDao();
    private final DioDao dioDao = new DioDao();
    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private final UtroseniDioDao utroseniDao = new UtroseniDioDao();
    private final Random rnd = new Random(42);

    public void ubaciAdministratora() {
        korisnik("Admin", "Wass", "admin", "admin123", Uloga.ADMIN, "admin@wass.ba", "032 000 000");
    }

    public void ubaciSve() {
        LocalDate danas = LocalDate.now();
        Database.uTransakciji(() -> {
            ubaciAdministratora();
            Korisnik dispecer = korisnik("Amra", "Begić", "dispecer", "dispecer123", Uloga.DISPECER, "servis@wass.ba", "060 111 2233");

            List<Majstor> majstori = List.of(
                    majstor("Ahmed", "Hodžić", "ahmed", "Toplotne pumpe", "Zenica", "061 222 333"),
                    majstor("Emir", "Mujić", "emir", "Klima uređaji", "Kakanj", "061 444 555"),
                    majstor("Haris", "Delić", "haris", "Kotlovi i centralno grijanje", "Zenica", "062 666 777"),
                    majstor("Nermin", "Kovač", "nermin", "Solarni sistemi i bojleri", "Travnik", "063 888 999"));

            List<Dio> dijelovi = ubaciSkladiste();
            List<Uredjaj> uredjaji = ubaciKupceIUredjaje(danas);
            ubaciNaloge(danas, dispecer, majstori, uredjaji, dijelovi);
            return null;
        });
    }

    private Korisnik korisnik(String ime, String prezime, String user, String lozinka, Uloga uloga, String email, String tel) {
        Korisnik k = new Korisnik(ime, prezime, user, uloga);
        k.setLozinkaHash(PasswordUtil.hash(lozinka));
        k.setEmail(email);
        k.setTelefon(tel);
        korisnikDao.insert(k);
        return k;
    }

    private Majstor majstor(String ime, String prezime, String user, String specijalnost, String grad, String tel) {
        Korisnik k = korisnik(ime, prezime, user, "majstor123", Uloga.MAJSTOR, user + "@wass.ba", tel);
        Majstor m = new Majstor();
        m.setKorisnikId(k.getId());
        m.setIme(ime);
        m.setPrezime(prezime);
        m.setSpecijalnost(specijalnost);
        m.setGrad(grad);
        m.setDostupan(true);
        majstorDao.insert(m);
        return m;
    }

    private List<Dio> ubaciSkladiste() {
        int elektro = kategorijaDao.insert("Elektro dijelovi");
        int hidro = kategorijaDao.insert("Hidraulika i ventili");
        int rashladni = kategorijaDao.insert("Rashladni sistem");
        int potrosni = kategorijaDao.insert("Potrošni materijal");
        int senzori = kategorijaDao.insert("Senzori i regulacija");

        List<Dio> d = new ArrayList<>();
        d.add(dio("EL-001", "Elektronska upravljačka ploča TP", elektro, "420.00", 4, 2));
        d.add(dio("EL-002", "Kondenzator 35 µF", elektro, "18.50", 25, 10));
        d.add(dio("EL-003", "Motor ventilatora vanjske jedinice", elektro, "165.00", 3, 2));
        d.add(dio("EL-004", "Grijač bojlera 2 kW", elektro, "45.00", 12, 5));
        d.add(dio("HI-001", "Cirkulaciona pumpa 25-60", hidro, "210.00", 6, 3));
        d.add(dio("HI-002", "Troputni ventil 3/4\"", hidro, "95.00", 2, 3));
        d.add(dio("HI-003", "Ekspanziona posuda 18 l", hidro, "78.00", 7, 3));
        d.add(dio("HI-004", "Sigurnosni ventil 3 bar", hidro, "22.00", 20, 8));
        d.add(dio("RA-001", "Rashladni plin R32 (kg)", rashladni, "38.00", 30, 10));
        d.add(dio("RA-002", "Filter dehidrator", rashladni, "27.50", 9, 5));
        d.add(dio("RA-003", "Bakarna cijev 1/4\" (m)", rashladni, "6.80", 80, 30));
        d.add(dio("PO-001", "Teflon traka", potrosni, "1.50", 60, 20));
        d.add(dio("PO-002", "Glikol za solarne sisteme (l)", potrosni, "9.90", 40, 20));
        d.add(dio("PO-003", "Filter vode 1\"", potrosni, "14.00", 15, 6));
        d.add(dio("SE-001", "NTC senzor temperature 10k", senzori, "16.00", 18, 8));
        d.add(dio("SE-002", "Sobni termostat WiFi", senzori, "89.00", 5, 4));
        d.add(dio("SE-003", "Presostat visokog pritiska", senzori, "54.00", 1, 2));
        return d;
    }

    private Dio dio(String sifra, String naziv, int kategorijaId, String cijena, int kolicina, int min) {
        Dio d = new Dio();
        d.setSifra(sifra);
        d.setNaziv(naziv);
        d.setKategorijaId(kategorijaId);
        d.setCijena(new BigDecimal(cijena));
        d.setKolicina(kolicina + 15);
        d.setMinZaliha(min);
        d.setJedinica(naziv.endsWith("(kg)") ? "kg" : naziv.endsWith("(m)") ? "m" : naziv.endsWith("(l)") ? "l" : "kom");
        dioDao.insert(d);
        return d;
    }

    private List<Uredjaj> ubaciKupceIUredjaje(LocalDate danas) {
        String[][] kupci = {
                {"Adnan", "Selimović", "061 123 456", "Bulevar Kralja Tvrtka 12", "Zenica"},
                {"Lejla", "Hasanović", "062 234 567", "Ulica Maršala Tita 45", "Zenica"},
                {"Mirza", "Imamović", "061 345 678", "Branilaca Bosne 8", "Kakanj"},
                {"Selma", "Kapetanović", "063 456 789", "Zmaja od Bosne 101", "Sarajevo"},
                {"Kenan", "Omerović", "061 567 890", "Bosanska 22", "Travnik"},
                {"Amina", "Halilović", "062 678 901", "Visočka 3", "Visoko"},
                {"Edin", "Bešić", "061 789 012", "Sarajevska 77", "Zenica"},
                {"Jasmina", "Pašić", "063 890 123", "Titova 15", "Kakanj"},
                {"Tarik", "Smajić", "061 901 234", "Kolodvorska 9", "Sarajevo"},
                {"Merima", "Zukić", "062 012 345", "Fra Grge Martića 31", "Vitez"},
                {"Dženan", "Ahmetović", "061 111 222", "Školska 5", "Zenica"},
                {"Nedžad", "Husić", "063 333 444", "Turalibegova 18", "Tuzla"},
        };
        String[][] modeli = {
                {"Toplotna pumpa", "Daikin", "Altherma 3 R 8kW"},
                {"Toplotna pumpa", "Mitsubishi", "Ecodan PUZ-WM85"},
                {"Klima uređaj", "Gree", "Pular 3.5kW"},
                {"Klima uređaj", "Midea", "Breezeless+ 2.6kW"},
                {"Kotao na pelet", "Centrometal", "EKO-CKS P 25"},
                {"Plinski kotao", "Vaillant", "ecoTEC plus 26"},
                {"Bojler", "Gorenje", "TGR 80 NG"},
                {"Solarni kolektor", "Viessmann", "Vitosol 100-FM"},
        };
        List<Uredjaj> uredjaji = new ArrayList<>();
        int sn = 1000;
        for (int i = 0; i < kupci.length; i++) {
            Kupac k = new Kupac();
            k.setIme(kupci[i][0]);
            k.setPrezime(kupci[i][1]);
            k.setTelefon(kupci[i][2]);
            k.setAdresa(kupci[i][3]);
            k.setGrad(kupci[i][4]);
            k.setEmail(kupci[i][0].toLowerCase().replace("ž", "z").replace("đ", "dj") + "@example.com");
            kupacDao.insert(k);

            int brojUredjaja = 1 + (i % 3 == 0 ? 1 : 0);
            for (int j = 0; j < brojUredjaja; j++) {
                String[] m = modeli[(i + j * 3) % modeli.length];
                Uredjaj u = new Uredjaj();
                u.setKupacId(k.getId());
                u.setKupacNaziv(k.getPunoIme());
                u.setVrsta(m[0]);
                u.setProizvodjac(m[1]);
                u.setModel(m[2]);
                u.setSerijskiBroj(m[1].substring(0, 3).toUpperCase() + "-" + (sn++) + "-" + (2020 + i % 5));
                LocalDate ugradnja = danas.minusDays(60L + rnd.nextInt(1400));
                u.setDatumUgradnje(ugradnja);
                u.setGarancijaDo(i == 1 || i == 6 ? danas.plusDays(10L + i) : ugradnja.plusYears(m[0].startsWith("Toplotna") ? 5 : 2));
                uredjajDao.insert(u);
                uredjaji.add(u);
            }
        }
        return uredjaji;
    }

    private void ubaciNaloge(LocalDate danas, Korisnik dispecer, List<Majstor> majstori, List<Uredjaj> uredjaji, List<Dio> dijelovi) {
        String[] kvarovi = {
                "Uređaj ne grije, na displeju greška E7.", "Curi voda ispod unutrašnje jedinice.",
                "Neobična buka vanjske jedinice pri radu.", "Uređaj se gasi nakon nekoliko minuta rada.",
                "Slab pritisak u sistemu grijanja, pada ispod 1 bar.", "Ne radi daljinski upravljač i WiFi modul.",
                "Redovni godišnji servis i čišćenje.", "Topla voda nije dovoljno topla."};
        String[] izvjestaji = {
                "Zamijenjen neispravan senzor temperature, sistem testiran i radi ispravno.",
                "Očišćen odvod kondenzata i filteri, provjerena hermetičnost.",
                "Zamijenjen kondenzator ventilatora, mjerena struja u granicama.",
                "Dopunjen rashladni plin, provjereni pritisci, uređaj radi normalno.",
                "Dopunjen sistem vodom, zamijenjen sigurnosni ventil, odzračeni radijatori.",
                "Urađen kompletan servis, čišćenje izmjenjivača i provjera parametara."};

        for (int i = 0; i < 46; i++) {
            Uredjaj u = uredjaji.get(rnd.nextInt(uredjaji.size()));
            Majstor m = majstori.get(rnd.nextInt(majstori.size()));
            LocalDateTime termin = danas.minusDays(5L + rnd.nextInt(235)).atTime(8 + rnd.nextInt(8), rnd.nextBoolean() ? 0 : 30);
            RadniNalog n = nalog(u, i % 7 == 0 ? TipNaloga.INSTALACIJA : TipNaloga.KVAR,
                    i % 7 == 0 ? "Ugradnja novog uređaja i puštanje u rad." : kvarovi[rnd.nextInt(kvarovi.length)],
                    Hitnost.values()[rnd.nextInt(4)], StatusNaloga.DODIJELJEN, termin, m, dispecer);
            int brojStavki = rnd.nextInt(3);
            for (int s = 0; s < brojStavki; s++) {
                Dio d = dijelovi.get(rnd.nextInt(dijelovi.size()));
                int kol = 1 + rnd.nextInt(2);
                if (dioDao.smanjiZalihu(d.getId(), kol)) {
                    UtroseniDio ud = new UtroseniDio(d, kol);
                    ud.setNalogId(n.getId());
                    utroseniDao.insert(ud);
                }
            }
            int trajanje = 45 + rnd.nextInt(8) * 15 + (n.getTip() == TipNaloga.INSTALACIJA ? 180 : 0);
            nalogDao.upisiIzvjestaj(n.getId(), izvjestaji[rnd.nextInt(izvjestaji.length)], trajanje,
                    termin.plusMinutes(trajanje));
            if (rnd.nextInt(10) < 8) {
                int ocjena = 3 + rnd.nextInt(3);
                nalogDao.upisiOcjenu(n.getId(), ocjena, ocjena == 5 ? "Kupac veoma zadovoljan, majstor ljubazan i brz." : null);
            }
        }

        LocalDate[] dani = {danas, danas, danas.plusDays(1), danas.plusDays(1), danas.plusDays(2), danas.plusDays(3)};
        for (int i = 0; i < dani.length; i++) {
            Uredjaj u = uredjaji.get((i * 5) % uredjaji.size());
            Majstor m = majstori.get(i % majstori.size());
            RadniNalog n = nalog(u, TipNaloga.KVAR, kvarovi[i % kvarovi.length], i == 0 ? Hitnost.HITNA : Hitnost.NORMALNA,
                    StatusNaloga.DODIJELJEN, dani[i].atTime(LocalTime.of(9 + i, 0)), m, dispecer);
            if (i == 0) {
                nalogDao.updateStatus(n.getId(), StatusNaloga.U_RADU);
            }
        }
        nalog(uredjaji.get(3), TipNaloga.KVAR, "Kupac prijavio da uređaj ne pali, molio hitan izlazak.", Hitnost.VISOKA,
                StatusNaloga.NOVI, null, null, dispecer);
        nalog(uredjaji.get(8), TipNaloga.INSTALACIJA, "Ugradnja dodatne unutrašnje jedinice u spavaću sobu.", Hitnost.NISKA,
                StatusNaloga.NOVI, danas.plusDays(6).atTime(10, 0), null, dispecer);
    }

    private RadniNalog nalog(Uredjaj u, TipNaloga tip, String opis, Hitnost hitnost, StatusNaloga status,
                            LocalDateTime termin, Majstor m, Korisnik kreirao) {
        RadniNalog n = new RadniNalog();
        n.setKupacId(u.getKupacId());
        n.setUredjajId(u.getId());
        n.setTip(tip);
        n.setOpis(opis);
        n.setHitnost(hitnost);
        n.setStatus(status);
        n.setTermin(termin);
        n.setMajstorId(m == null ? null : m.getId());
        n.setKreiraoId(kreirao.getId());
        nalogDao.insert(n);
        return n;
    }
}
