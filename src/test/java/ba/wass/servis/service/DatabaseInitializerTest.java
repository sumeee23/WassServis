package ba.wass.servis.service;

import ba.wass.servis.TestDb;
import ba.wass.servis.dao.KorisnikDao;
import ba.wass.servis.dao.KupacDao;
import ba.wass.servis.dao.RadniNalogDao;
import ba.wass.servis.model.StatusNaloga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseInitializerTest {

    @BeforeEach
    void pripremi() throws Exception {
        TestDb.novaBaza();
    }

    @Test
    void praznaBazaDobijaDemoPodatkeSamoJednom() throws Exception {
        assertTrue(DatabaseInitializer.inicijalizuj(true));
        assertEquals(6, new KorisnikDao().count());
        assertEquals(12, new KupacDao().count());
        assertEquals(2, new RadniNalogDao().countByStatus(StatusNaloga.NOVI));

        assertFalse(DatabaseInitializer.inicijalizuj(true));
        assertEquals(6, new KorisnikDao().count());
    }

    @Test
    void bezDemoPodatakaPostojiSamoAdministrator() throws Exception {
        assertTrue(DatabaseInitializer.inicijalizuj(false));
        assertEquals(1, new KorisnikDao().count());
        assertEquals(0, new RadniNalogDao().findAll().size());
    }
}
