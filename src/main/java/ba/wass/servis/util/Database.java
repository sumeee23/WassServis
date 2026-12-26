package ba.wass.servis.util;

import ba.wass.servis.dao.DaoException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

    @FunctionalInterface
    public interface SqlWork<T> {
        T run() throws SQLException;
    }

    private static volatile String url;
    private static volatile String user;
    private static volatile String password;
    private static final ThreadLocal<Connection> TRANSAKCIJA = new ThreadLocal<>();

    private Database() {
    }

    public static void configure(String url, String user, String password) {
        Database.url = url;
        Database.user = user;
        Database.password = password == null ? "" : password;
    }

    public static void configureFromAppConfig() {
        configure(AppConfig.get(AppConfig.DB_URL, ""),
                AppConfig.get(AppConfig.DB_USER, "root"),
                AppConfig.get(AppConfig.DB_PASSWORD, ""));
    }

    public static String getUrl() {
        return url;
    }

    public static Connection getConnection() throws SQLException {
        Connection tx = TRANSAKCIJA.get();
        if (tx != null) {
            return nonClosing(tx);
        }
        if (url == null || url.isBlank()) {
            throw new SQLException("Konekcija na bazu nije podešena.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static void testirajKonekciju() throws SQLException {
        try (Connection c = getConnection()) {
            if (!c.isValid(5)) {
                throw new SQLException("Konekcija na bazu nije ispravna.");
            }
        }
    }

    public static <T> T uTransakciji(SqlWork<T> work) {
        if (TRANSAKCIJA.get() != null) {
            try {
                return work.run();
            } catch (SQLException e) {
                throw new DaoException("Greška u radu s bazom: " + e.getMessage(), e);
            }
        }
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            TRANSAKCIJA.set(c);
            try {
                T rezultat = work.run();
                c.commit();
                return rezultat;
            } catch (SQLException e) {
                c.rollback();
                throw new DaoException("Greška u radu s bazom: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                TRANSAKCIJA.remove();
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DaoException("Greška pri radu s transakcijom: " + e.getMessage(), e);
        }
    }

    private static Connection nonClosing(Connection target) {
        return (Connection) Proxy.newProxyInstance(
                Database.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        return null;
                    }
                    try {
                        return method.invoke(target, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
