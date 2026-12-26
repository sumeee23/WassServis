package ba.wass.servis.dao;

import ba.wass.servis.model.Hitnost;
import ba.wass.servis.model.RadniNalog;
import ba.wass.servis.model.StatusNaloga;
import ba.wass.servis.model.TipNaloga;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RadniNalogDao extends BaseDao {

    private static final String SELECT =
            "SELECT n.*, CONCAT(k.ime, ' ', k.prezime) AS kupac_naziv, k.telefon AS kupac_telefon, k.adresa, k.grad, "
                    + "u.vrsta AS u_vrsta, u.proizvodjac AS u_proizvodjac, u.model AS u_model, u.serijski_broj AS u_sn, "
                    + "CONCAT(mk.ime, ' ', mk.prezime) AS majstor_naziv "
                    + "FROM radni_nalog n "
                    + "JOIN kupac k ON k.id = n.kupac_id "
                    + "LEFT JOIN uredjaj u ON u.id = n.uredjaj_id "
                    + "LEFT JOIN majstor m ON m.id = n.majstor_id "
                    + "LEFT JOIN korisnik mk ON mk.id = m.korisnik_id ";

    public record Filter(String pojam, StatusNaloga status, Integer majstorId, LocalDate od, LocalDate doDana,
                         boolean samoOtvoreni) {
        public static Filter svi() {
            return new Filter(null, null, null, null, null, false);
        }
    }

    public List<RadniNalog> find(Filter f) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (f.pojam() != null && !f.pojam().isBlank()) {
            String p = like(f.pojam());
            sql.append("AND (LOWER(CONCAT(k.ime, ' ', k.prezime)) LIKE ? OR LOWER(n.opis) LIKE ? OR LOWER(k.adresa) LIKE ? "
                    + "OR LOWER(k.grad) LIKE ? OR LOWER(u.serijski_broj) LIKE ? OR LOWER(u.model) LIKE ? ");
            for (int i = 0; i < 6; i++) params.add(p);
            Integer broj = parseBrojNaloga(f.pojam());
            if (broj != null) {
                sql.append("OR n.id = ? ");
                params.add(broj);
            }
            sql.append(") ");
        }
        if (f.status() != null) {
            sql.append("AND n.status = ? ");
            params.add(f.status());
        }
        if (f.samoOtvoreni()) {
            sql.append("AND n.status NOT IN ('ZAVRSEN', 'OTKAZAN') ");
        }
        if (f.majstorId() != null) {
            sql.append("AND n.majstor_id = ? ");
            params.add(f.majstorId());
        }
        if (f.od() != null) {
            sql.append("AND n.termin >= ? ");
            params.add(f.od().atStartOfDay());
        }
        if (f.doDana() != null) {
            sql.append("AND n.termin < ? ");
            params.add(f.doDana().plusDays(1).atStartOfDay());
        }
        sql.append("ORDER BY CASE WHEN n.status IN ('ZAVRSEN', 'OTKAZAN') THEN 1 ELSE 0 END, n.termin DESC, n.id DESC");
        return query(sql.toString(), RadniNalogDao::map, params.toArray());
    }

    public List<RadniNalog> findAll() {
        return find(Filter.svi());
    }

    public Optional<RadniNalog> findById(int id) {
        return queryOne(SELECT + "WHERE n.id = ?", RadniNalogDao::map, id);
    }

    public List<RadniNalog> findZaMajstoraNaDan(int majstorId, LocalDate dan) {
        return query(SELECT + "WHERE n.majstor_id = ? AND n.termin >= ? AND n.termin < ? AND n.status <> 'OTKAZAN' ORDER BY n.termin",
                RadniNalogDao::map, majstorId, dan.atStartOfDay(), dan.plusDays(1).atStartOfDay());
    }

    public List<RadniNalog> findOtvoreniZaMajstora(int majstorId) {
        return query(SELECT + "WHERE n.majstor_id = ? AND n.status IN ('DODIJELJEN', 'U_RADU') ORDER BY n.termin",
                RadniNalogDao::map, majstorId);
    }

    public List<RadniNalog> findRaspored(LocalDate od, LocalDate doDana) {
        return query(SELECT + "WHERE n.majstor_id IS NOT NULL AND n.status <> 'OTKAZAN' AND n.termin >= ? AND n.termin < ? "
                + "ORDER BY n.termin", RadniNalogDao::map, od.atStartOfDay(), doDana.plusDays(1).atStartOfDay());
    }

    public List<RadniNalog> findHistorijaUredjaja(int uredjajId) {
        return query(SELECT + "WHERE n.uredjaj_id = ? ORDER BY COALESCE(n.zavrseno, n.termin, n.kreiran) DESC",
                RadniNalogDao::map, uredjajId);
    }

    public List<RadniNalog> findZavrseniUPeriodu(LocalDate od, LocalDate doDana, Integer majstorId) {
        String sql = SELECT + "WHERE n.status = 'ZAVRSEN' AND n.zavrseno >= ? AND n.zavrseno < ? "
                + (majstorId != null ? "AND n.majstor_id = ? " : "") + "ORDER BY n.zavrseno";
        if (majstorId != null) {
            return query(sql, RadniNalogDao::map, od.atStartOfDay(), doDana.plusDays(1).atStartOfDay(), majstorId);
        }
        return query(sql, RadniNalogDao::map, od.atStartOfDay(), doDana.plusDays(1).atStartOfDay());
    }

    public int insert(RadniNalog n) {
        int id = insert("INSERT INTO radni_nalog (kupac_id, uredjaj_id, tip, opis, hitnost, status, termin, majstor_id, kreirao_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                n.getKupacId(), n.getUredjajId(), n.getTip(), n.getOpis(), n.getHitnost(), n.getStatus(),
                n.getTermin(), n.getMajstorId(), n.getKreiraoId());
        n.setId(id);
        return id;
    }

    public void update(RadniNalog n) {
        update("UPDATE radni_nalog SET kupac_id = ?, uredjaj_id = ?, tip = ?, opis = ?, hitnost = ?, status = ?, termin = ?, "
                        + "majstor_id = ? WHERE id = ?",
                n.getKupacId(), n.getUredjajId(), n.getTip(), n.getOpis(), n.getHitnost(), n.getStatus(),
                n.getTermin(), n.getMajstorId(), n.getId());
    }

    public void updateStatus(int id, StatusNaloga status) {
        String extra = switch (status) {
            case U_RADU -> ", zapoceto = ?";
            case ZAVRSEN -> ", zavrseno = ?";
            default -> "";
        };
        if (extra.isEmpty()) {
            update("UPDATE radni_nalog SET status = ? WHERE id = ?", status, id);
        } else {
            update("UPDATE radni_nalog SET status = ?" + extra + " WHERE id = ?", status, LocalDateTime.now(), id);
        }
    }

    public void upisiIzvjestaj(int id, String izvjestaj, int trajanjeMin, LocalDateTime zavrseno) {
        update("UPDATE radni_nalog SET izvjestaj = ?, trajanje_min = ?, status = ?, zavrseno = ? WHERE id = ?",
                izvjestaj, trajanjeMin, StatusNaloga.ZAVRSEN, zavrseno, id);
    }

    public void upisiOcjenu(int id, int ocjena, String komentar) {
        update("UPDATE radni_nalog SET ocjena = ?, komentar_kupca = ? WHERE id = ?", ocjena, komentar, id);
    }

    public void delete(int id) {
        update("DELETE FROM radni_nalog WHERE id = ?", id);
    }

    public int countByStatus(StatusNaloga status) {
        return queryInt("SELECT COUNT(*) FROM radni_nalog WHERE status = ?", status);
    }

    public int countKupca(int kupacId) {
        return queryInt("SELECT COUNT(*) FROM radni_nalog WHERE kupac_id = ?", kupacId);
    }

    static Integer parseBrojNaloga(String pojam) {
        String s = pojam.trim().toUpperCase().replace("RN-", "").replace("RN", "").replaceFirst("^0+(?=\\d)", "");
        if (s.matches("\\d{1,9}")) {
            return Integer.valueOf(s);
        }
        return null;
    }

    static RadniNalog map(ResultSet rs) throws SQLException {
        RadniNalog n = new RadniNalog();
        n.setId(rs.getInt("id"));
        n.setKupacId(rs.getInt("kupac_id"));
        n.setKupacNaziv(rs.getString("kupac_naziv"));
        n.setKupacTelefon(rs.getString("kupac_telefon"));
        n.setAdresa(rs.getString("adresa"));
        n.setGrad(rs.getString("grad"));
        n.setUredjajId(getInteger(rs, "uredjaj_id"));
        if (n.getUredjajId() != null) {
            StringBuilder opis = new StringBuilder();
            String vrsta = rs.getString("u_vrsta");
            String proizvodjac = rs.getString("u_proizvodjac");
            if (vrsta != null) opis.append(vrsta).append(' ');
            if (proizvodjac != null && !proizvodjac.isBlank()) opis.append(proizvodjac).append(' ');
            opis.append(rs.getString("u_model")).append(" (SN: ").append(rs.getString("u_sn")).append(')');
            n.setUredjajOpis(opis.toString());
        }
        n.setTip(TipNaloga.valueOf(rs.getString("tip")));
        n.setOpis(rs.getString("opis"));
        n.setHitnost(Hitnost.valueOf(rs.getString("hitnost")));
        n.setStatus(StatusNaloga.valueOf(rs.getString("status")));
        n.setTermin(getDateTime(rs, "termin"));
        n.setMajstorId(getInteger(rs, "majstor_id"));
        n.setMajstorNaziv(n.getMajstorId() == null ? null : rs.getString("majstor_naziv"));
        n.setKreiraoId(getInteger(rs, "kreirao_id"));
        n.setKreiran(getDateTime(rs, "kreiran"));
        n.setZapoceto(getDateTime(rs, "zapoceto"));
        n.setZavrseno(getDateTime(rs, "zavrseno"));
        n.setIzvjestaj(rs.getString("izvjestaj"));
        n.setTrajanjeMin(getInteger(rs, "trajanje_min"));
        n.setOcjena(getInteger(rs, "ocjena"));
        n.setKomentarKupca(rs.getString("komentar_kupca"));
        return n;
    }
}
