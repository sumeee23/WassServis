package ba.wass.servis.dao;

import ba.wass.servis.util.Database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class BaseDao {

    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapper.map(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw prevedi(e);
        }
    }

    protected <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> lista = query(sql, mapper, params);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.getFirst());
    }

    protected int queryInt(String sql, Object... params) {
        return queryOne(sql, rs -> rs.getInt(1), params).orElse(0);
    }

    protected int update(String sql, Object... params) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw prevedi(e);
        }
    }

    protected int insert(String sql, Object... params) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DaoException("Baza nije vratila ID novog zapisa.");
        } catch (SQLException e) {
            throw prevedi(e);
        }
    }

    protected static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            int idx = i + 1;
            switch (p) {
                case null -> ps.setObject(idx, null);
                case Enum<?> e -> ps.setString(idx, e.name());
                case LocalDate d -> ps.setObject(idx, d);
                case LocalDateTime dt -> ps.setObject(idx, dt);
                case BigDecimal bd -> ps.setBigDecimal(idx, bd);
                case Boolean b -> ps.setBoolean(idx, b);
                default -> ps.setObject(idx, p);
            }
        }
    }

    protected static DaoException prevedi(SQLException e) {
        String state = e.getSQLState();
        if (e instanceof SQLIntegrityConstraintViolationException || (state != null && state.startsWith("23"))) {
            String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (msg.contains("duplicate") || msg.contains("unique")) {
                return new DaoException("Zapis s istom jedinstvenom vrijednošću već postoji.", e);
            }
            if (msg.contains("foreign key") || msg.contains("referential")) {
                return new DaoException("Zapis se ne može obrisati ili izmijeniti jer ga koriste drugi podaci.", e);
            }
            return new DaoException("Podaci nisu ispravni: " + e.getMessage(), e);
        }
        return new DaoException("Greška u radu s bazom: " + e.getMessage(), e);
    }

    protected static Integer getInteger(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }

    protected static LocalDate getDate(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, LocalDate.class);
    }

    protected static LocalDateTime getDateTime(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, LocalDateTime.class);
    }

    protected static String like(String pojam) {
        return "%" + (pojam == null ? "" : pojam.trim().toLowerCase()) + "%";
    }
}
