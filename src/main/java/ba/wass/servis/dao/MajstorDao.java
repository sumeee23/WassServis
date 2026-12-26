package ba.wass.servis.dao;

import ba.wass.servis.model.Majstor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MajstorDao extends BaseDao {

    private static final String SELECT =
            "SELECT m.*, k.ime, k.prezime, k.telefon, k.aktivan FROM majstor m "
                    + "JOIN korisnik k ON k.id = m.korisnik_id ";

    public List<Majstor> findAktivni() {
        return query(SELECT + "WHERE k.aktivan = TRUE ORDER BY k.prezime, k.ime", MajstorDao::map);
    }

    public List<Majstor> findDostupni() {
        return query(SELECT + "WHERE k.aktivan = TRUE AND m.dostupan = TRUE ORDER BY k.prezime, k.ime", MajstorDao::map);
    }

    public List<Majstor> findAll() {
        return query(SELECT + "ORDER BY k.prezime, k.ime", MajstorDao::map);
    }

    public Optional<Majstor> findById(int id) {
        return queryOne(SELECT + "WHERE m.id = ?", MajstorDao::map, id);
    }

    public Optional<Majstor> findByKorisnikId(int korisnikId) {
        return queryOne(SELECT + "WHERE m.korisnik_id = ?", MajstorDao::map, korisnikId);
    }

    public int insert(Majstor m) {
        int id = insert("INSERT INTO majstor (korisnik_id, specijalnost, grad, dostupan) VALUES (?, ?, ?, ?)",
                m.getKorisnikId(), m.getSpecijalnost(), m.getGrad(), m.isDostupan());
        m.setId(id);
        return id;
    }

    public void update(Majstor m) {
        update("UPDATE majstor SET specijalnost = ?, grad = ?, dostupan = ? WHERE id = ?",
                m.getSpecijalnost(), m.getGrad(), m.isDostupan(), m.getId());
    }

    public Optional<Integer> korisnikIdZaMajstora(int majstorId) {
        return queryOne("SELECT korisnik_id FROM majstor WHERE id = ?", rs -> rs.getInt(1), majstorId);
    }

    static Majstor map(ResultSet rs) throws SQLException {
        Majstor m = new Majstor();
        m.setId(rs.getInt("id"));
        m.setKorisnikId(rs.getInt("korisnik_id"));
        m.setIme(rs.getString("ime"));
        m.setPrezime(rs.getString("prezime"));
        m.setTelefon(rs.getString("telefon"));
        m.setSpecijalnost(rs.getString("specijalnost"));
        m.setGrad(rs.getString("grad"));
        m.setDostupan(rs.getBoolean("dostupan"));
        m.setAktivan(rs.getBoolean("aktivan"));
        return m;
    }
}
