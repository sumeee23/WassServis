package ba.wass.servis.dao;

import ba.wass.servis.model.Kupac;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class KupacDao extends BaseDao {

    private static final String SELECT = "SELECT * FROM kupac ";

    public List<Kupac> findAll() {
        return query(SELECT + "ORDER BY prezime, ime", KupacDao::map);
    }

    public List<Kupac> search(String pojam) {
        String p = like(pojam);
        return query(SELECT + "WHERE LOWER(ime) LIKE ? OR LOWER(prezime) LIKE ? OR LOWER(CONCAT(ime, ' ', prezime)) LIKE ? "
                        + "OR LOWER(telefon) LIKE ? OR LOWER(adresa) LIKE ? OR LOWER(grad) LIKE ? ORDER BY prezime, ime",
                KupacDao::map, p, p, p, p, p, p);
    }

    public Optional<Kupac> findById(int id) {
        return queryOne(SELECT + "WHERE id = ?", KupacDao::map, id);
    }

    public int insert(Kupac k) {
        int id = insert("INSERT INTO kupac (ime, prezime, telefon, email, adresa, grad, napomena) VALUES (?, ?, ?, ?, ?, ?, ?)",
                k.getIme(), k.getPrezime(), k.getTelefon(), k.getEmail(), k.getAdresa(), k.getGrad(), k.getNapomena());
        k.setId(id);
        return id;
    }

    public void update(Kupac k) {
        update("UPDATE kupac SET ime = ?, prezime = ?, telefon = ?, email = ?, adresa = ?, grad = ?, napomena = ? WHERE id = ?",
                k.getIme(), k.getPrezime(), k.getTelefon(), k.getEmail(), k.getAdresa(), k.getGrad(), k.getNapomena(), k.getId());
    }

    public void delete(int id) {
        update("DELETE FROM kupac WHERE id = ?", id);
    }

    public int count() {
        return queryInt("SELECT COUNT(*) FROM kupac");
    }

    static Kupac map(ResultSet rs) throws SQLException {
        Kupac k = new Kupac();
        k.setId(rs.getInt("id"));
        k.setIme(rs.getString("ime"));
        k.setPrezime(rs.getString("prezime"));
        k.setTelefon(rs.getString("telefon"));
        k.setEmail(rs.getString("email"));
        k.setAdresa(rs.getString("adresa"));
        k.setGrad(rs.getString("grad"));
        k.setNapomena(rs.getString("napomena"));
        k.setKreiran(getDateTime(rs, "kreiran"));
        return k;
    }
}
