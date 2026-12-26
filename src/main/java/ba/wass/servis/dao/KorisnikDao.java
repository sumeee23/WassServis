package ba.wass.servis.dao;

import ba.wass.servis.model.Korisnik;
import ba.wass.servis.model.Uloga;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class KorisnikDao extends BaseDao {

    private static final String SELECT = "SELECT * FROM korisnik ";

    public List<Korisnik> findAll() {
        return query(SELECT + "ORDER BY prezime, ime", KorisnikDao::map);
    }

    public List<Korisnik> search(String pojam) {
        String p = like(pojam);
        return query(SELECT + "WHERE LOWER(ime) LIKE ? OR LOWER(prezime) LIKE ? OR LOWER(korisnicko_ime) LIKE ? "
                + "ORDER BY prezime, ime", KorisnikDao::map, p, p, p);
    }

    public Optional<Korisnik> findById(int id) {
        return queryOne(SELECT + "WHERE id = ?", KorisnikDao::map, id);
    }

    public Optional<Korisnik> findByKorisnickoIme(String korisnickoIme) {
        return queryOne(SELECT + "WHERE korisnicko_ime = ?", KorisnikDao::map, korisnickoIme);
    }

    public boolean postojiKorisnickoIme(String korisnickoIme, int osimId) {
        return queryInt("SELECT COUNT(*) FROM korisnik WHERE korisnicko_ime = ? AND id <> ?", korisnickoIme, osimId) > 0;
    }

    public int count() {
        return queryInt("SELECT COUNT(*) FROM korisnik");
    }

    public int countAktivnihAdmina() {
        return queryInt("SELECT COUNT(*) FROM korisnik WHERE uloga = ? AND aktivan = TRUE", Uloga.ADMIN);
    }

    public int insert(Korisnik k) {
        int id = insert("INSERT INTO korisnik (ime, prezime, korisnicko_ime, lozinka_hash, uloga, email, telefon, aktivan) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                k.getIme(), k.getPrezime(), k.getKorisnickoIme(), k.getLozinkaHash(), k.getUloga(),
                k.getEmail(), k.getTelefon(), k.isAktivan());
        k.setId(id);
        return id;
    }

    public void update(Korisnik k) {
        update("UPDATE korisnik SET ime = ?, prezime = ?, korisnicko_ime = ?, uloga = ?, email = ?, telefon = ?, aktivan = ? "
                        + "WHERE id = ?",
                k.getIme(), k.getPrezime(), k.getKorisnickoIme(), k.getUloga(), k.getEmail(), k.getTelefon(),
                k.isAktivan(), k.getId());
    }

    public void updateLozinka(int id, String hash) {
        update("UPDATE korisnik SET lozinka_hash = ? WHERE id = ?", hash, id);
    }

    public void delete(int id) {
        update("DELETE FROM korisnik WHERE id = ?", id);
    }

    static Korisnik map(ResultSet rs) throws SQLException {
        Korisnik k = new Korisnik();
        k.setId(rs.getInt("id"));
        k.setIme(rs.getString("ime"));
        k.setPrezime(rs.getString("prezime"));
        k.setKorisnickoIme(rs.getString("korisnicko_ime"));
        k.setLozinkaHash(rs.getString("lozinka_hash"));
        k.setUloga(Uloga.valueOf(rs.getString("uloga")));
        k.setEmail(rs.getString("email"));
        k.setTelefon(rs.getString("telefon"));
        k.setAktivan(rs.getBoolean("aktivan"));
        k.setKreiran(getDateTime(rs, "kreiran"));
        return k;
    }
}
