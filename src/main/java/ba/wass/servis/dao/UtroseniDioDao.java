package ba.wass.servis.dao;

import ba.wass.servis.model.UtroseniDio;

import java.util.List;

public class UtroseniDioDao extends BaseDao {

    public List<UtroseniDio> findByNalog(int nalogId) {
        return query("SELECT u.*, d.sifra, d.naziv, d.jedinica FROM utroseni_dio u JOIN dio d ON d.id = u.dio_id "
                + "WHERE u.nalog_id = ? ORDER BY u.id", rs -> {
            UtroseniDio u = new UtroseniDio();
            u.setId(rs.getInt("id"));
            u.setNalogId(rs.getInt("nalog_id"));
            u.setDioId(rs.getInt("dio_id"));
            u.setSifra(rs.getString("sifra"));
            u.setNaziv(rs.getString("naziv"));
            u.setJedinica(rs.getString("jedinica"));
            u.setKolicina(rs.getInt("kolicina"));
            u.setCijena(rs.getBigDecimal("cijena"));
            return u;
        }, nalogId);
    }

    public int insert(UtroseniDio u) {
        int id = insert("INSERT INTO utroseni_dio (nalog_id, dio_id, kolicina, cijena) VALUES (?, ?, ?, ?)",
                u.getNalogId(), u.getDioId(), u.getKolicina(), u.getCijena());
        u.setId(id);
        return id;
    }
}
