package ba.wass.servis.dao;

import ba.wass.servis.model.KategorijaDijela;

import java.util.List;

public class KategorijaDao extends BaseDao {

    public List<KategorijaDijela> findAll() {
        return query("SELECT id, naziv FROM kategorija_dijela ORDER BY naziv",
                rs -> new KategorijaDijela(rs.getInt("id"), rs.getString("naziv")));
    }

    public int insert(String naziv) {
        return insert("INSERT INTO kategorija_dijela (naziv) VALUES (?)", naziv.trim());
    }

    public void rename(int id, String naziv) {
        update("UPDATE kategorija_dijela SET naziv = ? WHERE id = ?", naziv.trim(), id);
    }

    public void delete(int id) {
        update("DELETE FROM kategorija_dijela WHERE id = ?", id);
    }
}
