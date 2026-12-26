package ba.wass.servis.util;

import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlScriptRunnerTest {

    @Test
    void razdvajaNaredbeIPreskaceKomentare() throws Exception {
        String sql = """
                -- komentar
                CREATE TABLE a (
                    id INT
                );

                INSERT INTO a VALUES (1);
                INSERT INTO a VALUES (2)
                """;
        List<String> naredbe = SqlScriptRunner.parse(new StringReader(sql));
        assertEquals(3, naredbe.size());
        assertTrue(naredbe.getFirst().startsWith("CREATE TABLE a"));
        assertFalse(naredbe.getFirst().endsWith(";"));
        assertEquals("INSERT INTO a VALUES (2)", naredbe.get(2));
    }

    @Test
    void semaImaSveTabele() throws Exception {
        try (var in = SqlScriptRunnerTest.class.getResourceAsStream("/db/schema.sql")) {
            assertNotNull(in);
            List<String> naredbe = SqlScriptRunner.parse(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertEquals(9, naredbe.size());
            for (String t : List.of("korisnik", "majstor", "kupac", "uredjaj", "kategorija_dijela", "dio",
                    "radni_nalog", "utroseni_dio", "notifikacija")) {
                assertTrue(naredbe.stream().anyMatch(n -> n.startsWith("CREATE TABLE IF NOT EXISTS " + t + " ")),
                        "nedostaje tabela " + t);
            }
        }
    }
}
