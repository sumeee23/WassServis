package ba.wass.servis.service;

import ba.wass.servis.dao.DioDao;
import ba.wass.servis.dao.NotifikacijaDao;
import ba.wass.servis.dao.UredjajDao;
import ba.wass.servis.model.Dio;
import ba.wass.servis.model.Notifikacija;
import ba.wass.servis.model.TipNotifikacije;
import ba.wass.servis.model.Uloga;
import ba.wass.servis.model.Uredjaj;
import ba.wass.servis.util.Formati;

import java.time.LocalDate;

public class NotifikacijaService {

    public static final int DANA_PRIJE_ISTEKA_GARANCIJE = 30;

    private final NotifikacijaDao notifikacijaDao = new NotifikacijaDao();
    private final DioDao dioDao = new DioDao();
    private final UredjajDao uredjajDao = new UredjajDao();

    public void obavijestiKorisnika(int korisnikId, TipNotifikacije tip, String poruka) {
        Notifikacija n = new Notifikacija();
        n.setKorisnikId(korisnikId);
        n.setTip(tip);
        n.setPoruka(poruka);
        notifikacijaDao.insert(n);
    }

    public boolean obavijestiUlogu(Uloga uloga, TipNotifikacije tip, String poruka, String kljuc) {
        String punKljuc = kljuc == null ? null : kljuc + "-" + uloga.name();
        if (punKljuc != null && notifikacijaDao.postojiKljuc(punKljuc)) {
            return false;
        }
        Notifikacija n = new Notifikacija();
        n.setUloga(uloga);
        n.setTip(tip);
        n.setPoruka(poruka);
        n.setKljuc(punKljuc);
        notifikacijaDao.insert(n);
        return true;
    }

    public void provjeriZalihuDijela(Dio d, LocalDate danas) {
        if (!d.isIspodMinimuma()) {
            return;
        }
        String poruka = "Dio " + d.getSifra() + " – " + d.getNaziv() + " je ispod minimalne zalihe (stanje: "
                + d.getKolicina() + ", minimum: " + d.getMinZaliha() + ").";
        String kljuc = "ZALIHA-" + d.getId() + "-" + danas;
        obavijestiUlogu(Uloga.DISPECER, TipNotifikacije.NISKA_ZALIHA, poruka, kljuc);
        obavijestiUlogu(Uloga.ADMIN, TipNotifikacije.NISKA_ZALIHA, poruka, kljuc);
    }

    public int provjeriSveZalihe(LocalDate danas) {
        int broj = 0;
        for (Dio d : dioDao.findIspodMinimuma()) {
            provjeriZalihuDijela(d, danas);
            broj++;
        }
        return broj;
    }

    public int provjeriGarancije(LocalDate danas) {
        int novih = 0;
        for (Uredjaj u : uredjajDao.findGarancijaIstice(danas, danas.plusDays(DANA_PRIJE_ISTEKA_GARANCIJE))) {
            String poruka = "Garancija ističe " + Formati.datum(u.getGarancijaDo()) + ": " + u.getOpis()
                    + ", kupac " + u.getKupacNaziv() + ".";
            String kljuc = "GAR-" + u.getId() + "-" + u.getGarancijaDo();
            if (obavijestiUlogu(Uloga.DISPECER, TipNotifikacije.GARANCIJA, poruka, kljuc)) {
                novih++;
            }
        }
        return novih;
    }
}
