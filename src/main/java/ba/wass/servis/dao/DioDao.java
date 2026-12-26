package ba.wass.servis.dao;

import ba.wass.servis.model.Dio;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DioDao extends BaseDao {

    private static final String SELECT =
            "SELECT d.*, k.naziv AS kategorija_naziv FROM dio d LEFT JOIN kategorija_dijela k ON k.id = d.kategorija_id ";

    public List<Dio> findAll() {
        return query(SELECT + "ORDER BY d.naziv", DioDao::map);
    }

    public List<Dio> search(String pojam, Integer kategorijaId) {
        String p = like(pojam);
        if (kategorijaId == null) {
            return query(SELECT + "WHERE LOWER(d.sifra) LIKE ? OR LOWER(d.naziv) LIKE ? ORDER BY d.naziv", DioDao::map, p, p);
        }
        return query(SELECT + "WHERE (LOWER(d.sifra) LIKE ? OR LOWER(d.naziv) LIKE ?) AND d.kategorija_id = ? ORDER BY d.naziv",
                DioDao::map, p, p, kategorijaId);
    }

    public Optional<Dio> findById(int id) {
        return queryOne(SELECT + "WHERE d.id = ?", DioDao::map, id);
    }

    public List<Dio> findIspodMinimuma() {
        return query(SELECT + "WHERE d.kolicina < d.min_zaliha ORDER BY d.naziv", DioDao::map);
    }

    public boolean postojiSifra(String sifra, int osimId) {
        return queryInt("SELECT COUNT(*) FROM dio WHERE sifra = ? AND id <> ?", sifra, osimId) > 0;
    }

    public int insert(Dio d) {
        int id = insert("INSERT INTO dio (sifra, naziv, kategorija_id, cijena, kolicina, min_zaliha, jedinica) VALUES (?, ?, ?, ?, ?, ?, ?)",
                d.getSifra(), d.getNaziv(), d.getKategorijaId(), d.getCijena(), d.getKolicina(), d.getMinZaliha(), d.getJedinica());
        d.setId(id);
        return id;
    }

    public void update(Dio d) {
        update("UPDATE dio SET sifra = ?, naziv = ?, kategorija_id = ?, cijena = ?, kolicina = ?, min_zaliha = ?, jedinica = ? WHERE id = ?",
                d.getSifra(), d.getNaziv(), d.getKategorijaId(), d.getCijena(), d.getKolicina(), d.getMinZaliha(),
                d.getJedinica(), d.getId());
    }

    public void delete(int id) {
        update("DELETE FROM dio WHERE id = ?", id);
    }

    public boolean smanjiZalihu(int dioId, int kolicina) {
        return update("UPDATE dio SET kolicina = kolicina - ? WHERE id = ? AND kolicina >= ?", kolicina, dioId, kolicina) == 1;
    }

    public void povecajZalihu(int dioId, int kolicina) {
        update("UPDATE dio SET kolicina = kolicina + ? WHERE id = ?", kolicina, dioId);
    }

    static Dio map(ResultSet rs) throws SQLException {
        Dio d = new Dio();
        d.setId(rs.getInt("id"));
        d.setSifra(rs.getString("sifra"));
        d.setNaziv(rs.getString("naziv"));
        d.setKategorijaId(getInteger(rs, "kategorija_id"));
        d.setKategorijaNaziv(rs.getString("kategorija_naziv"));
        d.setCijena(rs.getBigDecimal("cijena"));
        d.setKolicina(rs.getInt("kolicina"));
        d.setMinZaliha(rs.getInt("min_zaliha"));
        d.setJedinica(rs.getString("jedinica"));
        return d;
    }
}
