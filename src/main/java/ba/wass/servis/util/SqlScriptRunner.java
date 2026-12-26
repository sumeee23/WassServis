package ba.wass.servis.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class SqlScriptRunner {

    private SqlScriptRunner() {
    }

    public static List<String> parse(Reader reader) throws IOException {
        List<String> naredbe = new ArrayList<>();
        StringBuilder trenutna = new StringBuilder();
        try (BufferedReader br = new BufferedReader(reader)) {
            String linija;
            while ((linija = br.readLine()) != null) {
                String trimmed = linija.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                trenutna.append(linija).append('\n');
                if (trimmed.endsWith(";")) {
                    String sql = trenutna.toString().trim();
                    naredbe.add(sql.substring(0, sql.length() - 1).trim());
                    trenutna.setLength(0);
                }
            }
        }
        String ostatak = trenutna.toString().trim();
        if (!ostatak.isEmpty()) {
            naredbe.add(ostatak);
        }
        return naredbe;
    }

    public static void run(Connection c, Reader reader) throws IOException, SQLException {
        try (Statement st = c.createStatement()) {
            for (String sql : parse(reader)) {
                st.execute(sql);
            }
        }
    }

    public static void runResource(Connection c, String resource) throws IOException, SQLException {
        try (InputStream in = SqlScriptRunner.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Nije pronađena skripta: " + resource);
            }
            run(c, new InputStreamReader(in, StandardCharsets.UTF_8));
        }
    }
}
