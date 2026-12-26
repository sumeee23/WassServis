package ba.wass.servis.service;

import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.util.Database;
import ba.wass.servis.util.SqlScriptRunner;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static boolean inicijalizuj(boolean demoPodaci) throws SQLException, IOException {
        try (Connection c = Database.getConnection()) {
            SqlScriptRunner.runResource(c, "/db/schema.sql");
        }
        if (new KorisnikDao().count() > 0) {
            return false;
        }
        DemoDataSeeder seeder = new DemoDataSeeder();
        if (demoPodaci) {
            seeder.ubaciSve();
        } else {
            seeder.ubaciAdministratora();
        }
        return true;
    }
}
