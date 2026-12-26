package ba.wass.servis.dao;

import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Notifikacija;
import ba.wass.servis.model.TipNotifikacije;
import ba.wass.servis.model.Uloga;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class NotifikacijaDao extends BaseDao {

    private static final String ZA_KORISNIKA = "(korisnik_id = ? OR (korisnik_id IS NULL AND uloga = ?))";

    public int insert(Notifikacija n) {
        int id = insert("INSERT INTO notifikacija (korisnik_id, uloga, tip, poruka, kljuc) VALUES (?, ?, ?, ?, ?)",
                n.getKorisnikId(), n.getUloga(), n.getTip(), n.getPoruka(), n.getKljuc());
        n.setId(id);
        return id;
    }

    public boolean postojiKljuc(String kljuc) {
        return queryInt("SELECT COUNT(*) FROM notifikacija WHERE kljuc = ?", kljuc) > 0;
    }

    public List<Notifikacija> findZaKorisnika(Korisnik k, boolean samoNeprocitane) {
        return query("SELECT * FROM notifikacija WHERE " + ZA_KORISNIKA
                        + (samoNeprocitane ? " AND procitana = FALSE" : "") + " ORDER BY kreirana DESC, id DESC",
                NotifikacijaDao::map, k.getId(), k.getUloga());
    }

    public int countNeprocitane(Korisnik k) {
        return queryInt("SELECT COUNT(*) FROM notifikacija WHERE " + ZA_KORISNIKA + " AND procitana = FALSE",
                k.getId(), k.getUloga());
    }

    public int maxNeprocitanaId(Korisnik k) {
        return queryInt("SELECT COALESCE(MAX(id), 0) FROM notifikacija WHERE " + ZA_KORISNIKA + " AND procitana = FALSE",
                k.getId(), k.getUloga());
    }

    public void oznaciProcitanu(int id) {
        update("UPDATE notifikacija SET procitana = TRUE WHERE id = ?", id);
    }

    public void oznaciSveProcitane(Korisnik k) {
        update("UPDATE notifikacija SET procitana = TRUE WHERE " + ZA_KORISNIKA, k.getId(), k.getUloga());
    }

    static Notifikacija map(ResultSet rs) throws SQLException {
        Notifikacija n = new Notifikacija();
        n.setId(rs.getInt("id"));
        n.setKorisnikId(getInteger(rs, "korisnik_id"));
        String uloga = rs.getString("uloga");
        n.setUloga(uloga == null ? null : Uloga.valueOf(uloga));
        n.setTip(TipNotifikacije.valueOf(rs.getString("tip")));
        n.setPoruka(rs.getString("poruka"));
        n.setKljuc(rs.getString("kljuc"));
        n.setProcitana(rs.getBoolean("procitana"));
        n.setKreirana(getDateTime(rs, "kreirana"));
        return n;
    }
}
