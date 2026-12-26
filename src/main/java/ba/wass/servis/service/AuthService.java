package ba.wass.servis.service;

import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Majstor;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.util.PasswordUtil;
import ba.wass.servis.util.Session;

public class AuthService {

    private static final String POGRESNI_PODACI = "Pogrešno korisničko ime ili lozinka.";

    private final KorisnikDao korisnikDao;
    private final MajstorDao majstorDao;

    public AuthService() {
        this(new KorisnikDao(), new MajstorDao());
    }

    public AuthService(KorisnikDao korisnikDao, MajstorDao majstorDao) {
        this.korisnikDao = korisnikDao;
        this.majstorDao = majstorDao;
    }

    public Korisnik prijava(String korisnickoIme, String lozinka) {
        if (korisnickoIme == null || korisnickoIme.isBlank() || lozinka == null || lozinka.isEmpty()) {
            throw new ServiceException("Unesite korisničko ime i lozinku.");
        }
        Korisnik k = korisnikDao.findByKorisnickoIme(korisnickoIme.trim())
                .orElseThrow(() -> new ServiceException(POGRESNI_PODACI));
        if (!PasswordUtil.provjeri(lozinka, k.getLozinkaHash())) {
            throw new ServiceException(POGRESNI_PODACI);
        }
        if (!k.isAktivan()) {
            throw new ServiceException("Korisnički nalog je deaktiviran. Obratite se administratoru.");
        }
        Majstor m = null;
        if (k.getUloga() == Uloga.MAJSTOR) {
            m = majstorDao.findByKorisnikId(k.getId())
                    .orElseThrow(() -> new ServiceException("Za ovog korisnika ne postoji evidencija majstora."));
        }
        Session.prijavi(k, m);
        return k;
    }

    public void odjava() {
        Session.odjavi();
    }

    public void promijeniLozinku(Korisnik k, String staraLozinka, String novaLozinka, String potvrda) {
        Korisnik izBaze = korisnikDao.findById(k.getId())
                .orElseThrow(() -> new ServiceException("Korisnik ne postoji."));
        if (!PasswordUtil.provjeri(staraLozinka, izBaze.getLozinkaHash())) {
            throw new ServiceException("Trenutna lozinka nije ispravna.");
        }
        postaviLozinku(k.getId(), novaLozinka, potvrda);
    }

    public void postaviLozinku(int korisnikId, String novaLozinka, String potvrda) {
        if (novaLozinka == null || !novaLozinka.equals(potvrda)) {
            throw new ServiceException("Nova lozinka i potvrda se ne podudaraju.");
        }
        String greska = PasswordUtil.provjeriJacinu(novaLozinka);
        if (greska != null) {
            throw new ServiceException(greska);
        }
        korisnikDao.updateLozinka(korisnikId, PasswordUtil.hash(novaLozinka));
    }
}
