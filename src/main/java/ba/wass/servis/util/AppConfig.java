package ba.wass.servis.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {

    public static final String DB_URL = "db.url";
    public static final String DB_USER = "db.user";
    public static final String DB_PASSWORD = "db.password";
    public static final String DEMO_DATA = "demo.data";

    private static final Path USER_FILE = Path.of(System.getProperty("user.home"), ".wassservis", "app.properties");
    private static final Properties PROPS = new Properties();

    static {
        reload();
    }

    private AppConfig() {
    }

    public static synchronized void reload() {
        PROPS.clear();
        try (InputStream in = AppConfig.class.getResourceAsStream("/app.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException ignored) {
        }
        if (Files.isRegularFile(USER_FILE)) {
            try (InputStream in = Files.newInputStream(USER_FILE)) {
                PROPS.load(in);
            } catch (IOException ignored) {
            }
        }
        override(DB_URL, "WASS_DB_URL");
        override(DB_USER, "WASS_DB_USER");
        override(DB_PASSWORD, "WASS_DB_PASSWORD");
    }

    private static void override(String key, String env) {
        String value = System.getenv(env);
        if (value != null && !value.isBlank()) {
            PROPS.setProperty(key, value);
        }
    }

    public static synchronized String get(String key, String def) {
        return PROPS.getProperty(key, def);
    }

    public static boolean getBoolean(String key, boolean def) {
        return Boolean.parseBoolean(get(key, String.valueOf(def)));
    }

    public static synchronized void sacuvajKonekciju(String url, String user, String password) throws IOException {
        Properties userProps = new Properties();
        if (Files.isRegularFile(USER_FILE)) {
            try (InputStream in = Files.newInputStream(USER_FILE)) {
                userProps.load(in);
            }
        }
        userProps.setProperty(DB_URL, url);
        userProps.setProperty(DB_USER, user);
        userProps.setProperty(DB_PASSWORD, password);
        Files.createDirectories(USER_FILE.getParent());
        try (OutputStream out = Files.newOutputStream(USER_FILE)) {
            userProps.store(out, "WassServis - lokalna podesavanja");
        }
        reload();
    }

    public static Path getUserFile() {
        return USER_FILE;
    }
}
