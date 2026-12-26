package ba.wass.servis.dao;

import ba.wass.servis.model.Uredjaj;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class UredjajDao extends BaseDao {

    private static final String SELECT =
            "SELECT u.*, CONCAT(k.ime, ' ', k.prezime) AS kupac_naziv FROM uredjaj u JOIN kupac k ON k.id = u.kupac_id ";

    public List<Uredjaj> findAll() {
        return query(SELECT + "ORDER BY k.prezime, u.model", UredjajDao::map);
    }

    public List<Uredjaj> findByKupac(int kupacId) {
        return query(SELECT + "WHERE u.kupac_id = ? ORDER BY u.datum_ugradnje DESC", UredjajDao::map, kupacId);
    }

    public Optional<Uredjaj> findById(int id) {
        return queryOne(SELECT + "WHERE u.id = ?", UredjajDao::map, id);
    }

    public List<Uredjaj> search(String pojam) {
        String p = like(pojam);
        return query(SELECT + "WHERE LOWER(u.serijski_broj) LIKE ? OR LOWER(u.model) LIKE ? OR LOWER(u.proizvodjac) LIKE ? "
                        + "OR LOWER(u.vrsta) LIKE ? OR LOWER(CONCAT(k.ime, ' ', k.prezime)) LIKE ? ORDER BY k.prezime, u.model",
                UredjajDao::map, p, p, p, p, p);
    }

    public List<Uredjaj> findGarancijaIstice(LocalDate od, LocalDate doDana) {
        return query(SELECT + "WHERE u.garancija_do BETWEEN ? AND ? ORDER BY u.garancija_do", UredjajDao::map, od, doDana);
    }

    public boolean postojiSerijskiBroj(String serijskiBroj, int osimId) {
        return queryInt("SELECT COUNT(*) FROM uredjaj WHERE serijski_broj = ? AND id <> ?", serijskiBroj, osimId) > 0;
    }

    public int insert(Uredjaj u) {
        int id = insert("INSERT INTO uredjaj (kupac_id, vrsta, proizvodjac, model, serijski_broj, datum_ugradnje, garancija_do, napomena) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                u.getKupacId(), u.getVrsta(), u.getProizvodjac(), u.getModel(), u.getSerijskiBroj(),
                u.getDatumUgradnje(), u.getGarancijaDo(), u.getNapomena());
        u.setId(id);
        return id;
    }

    public void update(Uredjaj u) {
        update("UPDATE uredjaj SET kupac_id = ?, vrsta = ?, proizvodjac = ?, model = ?, serijski_broj = ?, datum_ugradnje = ?, "
                        + "garancija_do = ?, napomena = ? WHERE id = ?",
                u.getKupacId(), u.getVrsta(), u.getProizvodjac(), u.getModel(), u.getSerijskiBroj(),
                u.getDatumUgradnje(), u.getGarancijaDo(), u.getNapomena(), u.getId());
    }

    public void delete(int id) {
        update("DELETE FROM uredjaj WHERE id = ?", id);
    }

    static Uredjaj map(ResultSet rs) throws SQLException {
        Uredjaj u = new Uredjaj();
        u.setId(rs.getInt("id"));
        u.setKupacId(rs.getInt("kupac_id"));
        u.setKupacNaziv(rs.getString("kupac_naziv"));
        u.setVrsta(rs.getString("vrsta"));
        u.setProizvodjac(rs.getString("proizvodjac"));
        u.setModel(rs.getString("model"));
        u.setSerijskiBroj(rs.getString("serijski_broj"));
        u.setDatumUgradnje(getDate(rs, "datum_ugradnje"));
        u.setGarancijaDo(getDate(rs, "garancija_do"));
        u.setNapomena(rs.getString("napomena"));
        return u;
    }
}
