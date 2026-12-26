package ba.wass.servis.service;

import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.util.Database;
import ba.wass.servis.util.PasswordUtil;
import ba.wass.servis.util.Validator;

import java.util.Optional;

public class KorisnikService {

    private final KorisnikDao korisnikDao = new KorisnikDao();
    private final MajstorDao majstorDao = new MajstorDao();

    public void validiraj(Korisnik k) {
        Validator v = new Validator()
                .obavezno(k.getIme(), "Ime")
                .obavezno(k.getPrezime(), "Prezime")
                .obavezno(k.getKorisnickoIme(), "Korisničko ime")
                .korisnickoIme(k.getKorisnickoIme())
                .obavezno(k.getUloga(), "Uloga")
                .email(k.getEmail(), "E-mail")
                .telefon(k.getTelefon(), "Telefon");
        if (!v.isValid()) {
            throw new ServiceException(v.poruka());
        }
        if (korisnikDao.postojiKorisnickoIme(k.getKorisnickoIme(), k.getId())) {
            throw new ServiceException("Korisničko ime '" + k.getKorisnickoIme() + "' je zauzeto.");
        }
    }

    public Korisnik kreiraj(Korisnik k, String lozinka, Majstor podaciMajstora) {
        validiraj(k);
        String greska = PasswordUtil.provjeriJacinu(lozinka);
        if (greska != null) {
            throw new ServiceException(greska);
        }
        k.setLozinkaHash(PasswordUtil.hash(lozinka));
        return Database.uTransakciji(() -> {
            korisnikDao.insert(k);
            if (k.getUloga() == Uloga.MAJSTOR) {
                Majstor m = podaciMajstora != null ? podaciMajstora : new Majstor();
                m.setKorisnikId(k.getId());
                majstorDao.insert(m);
            }
            return k;
        });
    }

    public void azuriraj(Korisnik k, Majstor podaciMajstora) {
        validiraj(k);
        Korisnik stari = korisnikDao.findById(k.getId()).orElseThrow(() -> new ServiceException("Korisnik ne postoji."));
        boolean biviAdmin = stari.getUloga() == Uloga.ADMIN && stari.isAktivan();
        boolean ostajeAdmin = k.getUloga() == Uloga.ADMIN && k.isAktivan();
        if (biviAdmin && !ostajeAdmin && korisnikDao.countAktivnihAdmina() <= 1) {
            throw new ServiceException("Sistem mora imati barem jednog aktivnog administratora.");
        }
        Database.uTransakciji(() -> {
            korisnikDao.update(k);
            if (k.getUloga() == Uloga.MAJSTOR) {
                Optional<Majstor> postojeci = majstorDao.findByKorisnikId(k.getId());
                Majstor m = podaciMajstora != null ? podaciMajstora : postojeci.orElse(new Majstor());
                m.setKorisnikId(k.getId());
                if (postojeci.isPresent()) {
                    m.setId(postojeci.get().getId());
                    majstorDao.update(m);
                } else {
                    majstorDao.insert(m);
                }
            }
            return null;
        });
    }

    public void obrisi(Korisnik k, Korisnik trenutni) {
        if (k.getId() == trenutni.getId()) {
            throw new ServiceException("Ne možete obrisati vlastiti korisnički nalog.");
        }
        if (k.getUloga() == Uloga.ADMIN && k.isAktivan() && korisnikDao.countAktivnihAdmina() <= 1) {
            throw new ServiceException("Sistem mora imati barem jednog aktivnog administratora.");
        }
        korisnikDao.delete(k.getId());
    }
}
