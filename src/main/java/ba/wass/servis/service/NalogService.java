package ba.wass.servis.service;

import ba.wass.servis.dao.DioDao;
import ba.wass.servis.dao.MajstorDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.dao.UtroseniDioDao;
import ba.wass.servis.model.Dio;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.model.TipNotifikacije;
import ba.wass.servis.model.UtroseniDio;
import ba.wass.servis.util.Database;
import ba.wass.servis.util.Formati;
import ba.wass.servis.util.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NalogService {

    private final RadniNalogDao nalogDao = new RadniNalogDao();
    private final UtroseniDioDao utroseniDao = new UtroseniDioDao();
    private final DioDao dioDao = new DioDao();
    private final MajstorDao majstorDao = new MajstorDao();
    private final NotifikacijaService notifikacije = new NotifikacijaService();

    public void validiraj(RadniNalog n) {
        Validator v = new Validator()
                .uslov(n.getKupacId() > 0, "Kupac je obavezno polje.")
                .obavezno(n.getTip(), "Tip naloga")
                .obavezno(n.getHitnost(), "Hitnost")
                .obavezno(n.getOpis(), "Opis problema")
                .maxDuzina(n.getOpis(), 1000, "Opis problema")
                .uslov(n.getMajstorId() == null || n.getTermin() != null, "Za dodjelu majstoru potrebno je odrediti termin.");
        if (!v.isValid()) {
            throw new ServiceException(v.poruka());
        }
    }

    public RadniNalog kreiraj(RadniNalog n, Integer kreiraoId) {
        validiraj(n);
        n.setKreiraoId(kreiraoId);
        n.setStatus(n.getMajstorId() != null ? StatusNaloga.DODIJELJEN : StatusNaloga.NOVI);
        return Database.uTransakciji(() -> {
            nalogDao.insert(n);
            if (n.getMajstorId() != null) {
                obavijestiMajstora(n);
            }
            return n;
        });
    }

    public void azuriraj(RadniNalog n) {
        validiraj(n);
        RadniNalog stari = nalogDao.findById(n.getId()).orElseThrow(() -> new ServiceException("Nalog ne postoji."));
        if (!stari.getStatus().isOtvoren()) {
            throw new ServiceException("Završen ili otkazan nalog se ne može mijenjati.");
        }
        boolean noviMajstor = n.getMajstorId() != null && !n.getMajstorId().equals(stari.getMajstorId());
        if (n.getMajstorId() == null && stari.getStatus() == StatusNaloga.DODIJELJEN) {
            n.setStatus(StatusNaloga.NOVI);
        } else if (n.getMajstorId() != null && stari.getStatus() == StatusNaloga.NOVI) {
            n.setStatus(StatusNaloga.DODIJELJEN);
        } else {
            n.setStatus(stari.getStatus());
        }
        Database.uTransakciji(() -> {
            nalogDao.update(n);
            if (noviMajstor) {
                obavijestiMajstora(n);
            }
            return null;
        });
    }

    public void dodijeli(int nalogId, int majstorId, LocalDateTime termin) {
        RadniNalog n = nalogDao.findById(nalogId).orElseThrow(() -> new ServiceException("Nalog ne postoji."));
        if (!n.getStatus().mozePreciU(StatusNaloga.DODIJELJEN)) {
            throw new ServiceException("Nalog u statusu '" + n.getStatus() + "' se ne može dodijeliti.");
        }
        if (termin == null) {
            throw new ServiceException("Termin je obavezan pri dodjeli naloga.");
        }
        n.setMajstorId(majstorId);
        n.setTermin(termin);
        n.setStatus(StatusNaloga.DODIJELJEN);
        Database.uTransakciji(() -> {
            nalogDao.update(n);
            obavijestiMajstora(n);
            return null;
        });
    }

    public void promijeniStatus(int nalogId, StatusNaloga novi) {
        RadniNalog n = nalogDao.findById(nalogId).orElseThrow(() -> new ServiceException("Nalog ne postoji."));
        if (!n.getStatus().mozePreciU(novi)) {
            throw new ServiceException("Nije dozvoljena promjena statusa iz '" + n.getStatus() + "' u '" + novi + "'.");
        }
        if (novi == StatusNaloga.ZAVRSEN) {
            throw new ServiceException("Za završetak naloga potrebno je upisati izvještaj.");
        }
        nalogDao.updateStatus(nalogId, novi);
    }

    public void zavrsi(int nalogId, String izvjestaj, int trajanjeMin, List<UtroseniDio> stavke) {
        if (izvjestaj == null || izvjestaj.isBlank()) {
            throw new ServiceException("Opis urađenog posla je obavezan.");
        }
        if (izvjestaj.length() > 2000) {
            throw new ServiceException("Izvještaj može imati najviše 2000 znakova.");
        }
        if (trajanjeMin <= 0) {
            throw new ServiceException("Trajanje rada mora biti veće od 0 minuta.");
        }
        Map<Integer, Integer> poDijelu = new LinkedHashMap<>();
        for (UtroseniDio s : stavke) {
            if (s.getKolicina() <= 0) {
                throw new ServiceException("Količina dijela mora biti veća od 0.");
            }
            poDijelu.merge(s.getDioId(), s.getKolicina(), Integer::sum);
        }
        LocalDate danas = LocalDate.now();
        Database.uTransakciji(() -> {
            RadniNalog n = nalogDao.findById(nalogId).orElseThrow(() -> new ServiceException("Nalog ne postoji."));
            if (n.getStatus() != StatusNaloga.U_RADU && n.getStatus() != StatusNaloga.DODIJELJEN) {
                throw new ServiceException("Nalog u statusu '" + n.getStatus() + "' se ne može završiti.");
            }
            List<Dio> zaProvjeru = new ArrayList<>();
            for (Map.Entry<Integer, Integer> e : poDijelu.entrySet()) {
                Dio d = dioDao.findById(e.getKey()).orElseThrow(() -> new ServiceException("Dio ne postoji."));
                if (!dioDao.smanjiZalihu(d.getId(), e.getValue())) {
                    throw new ServiceException("Nema dovoljno na stanju: " + d.getSifra() + " – " + d.getNaziv()
                            + " (stanje: " + d.getKolicina() + ", traženo: " + e.getValue() + ").");
                }
                UtroseniDio u = new UtroseniDio(d, e.getValue());
                u.setNalogId(nalogId);
                utroseniDao.insert(u);
                d.setKolicina(d.getKolicina() - e.getValue());
                zaProvjeru.add(d);
            }
            if (n.getZapoceto() == null) {
                nalogDao.updateStatus(nalogId, StatusNaloga.U_RADU);
            }
            nalogDao.upisiIzvjestaj(nalogId, izvjestaj.trim(), trajanjeMin, LocalDateTime.now());
            for (Dio d : zaProvjeru) {
                notifikacije.provjeriZalihuDijela(d, danas);
            }
            return null;
        });
    }

    public void ocijeni(int nalogId, int ocjena, String komentar) {
        if (ocjena < 1 || ocjena > 5) {
            throw new ServiceException("Ocjena mora biti od 1 do 5.");
        }
        RadniNalog n = nalogDao.findById(nalogId).orElseThrow(() -> new ServiceException("Nalog ne postoji."));
        if (n.getStatus() != StatusNaloga.ZAVRSEN) {
            throw new ServiceException("Ocjena se može upisati samo za završen nalog.");
        }
        nalogDao.upisiOcjenu(nalogId, ocjena, komentar == null || komentar.isBlank() ? null : komentar.trim());
    }

    public void otkazi(int nalogId) {
        promijeniStatus(nalogId, StatusNaloga.OTKAZAN);
    }

    private void obavijestiMajstora(RadniNalog n) {
        majstorDao.korisnikIdZaMajstora(n.getMajstorId()).ifPresent(korisnikId -> {
            String termin = n.getTermin() == null ? "" : " za " + Formati.datumVrijeme(n.getTermin());
            notifikacije.obavijestiKorisnika(korisnikId, TipNotifikacije.NOVI_NALOG,
                    "Dodijeljen vam je nalog " + n.getBroj() + termin + " (" + n.getTip() + ", hitnost: " + n.getHitnost() + ").");
        });
    }
}
