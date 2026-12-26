package ba.wass.servis.controller;

import ba.wass.servis.model.Uloga;

import java.util.EnumSet;
import java.util.Set;

public enum Ekran {
    NALOZI("Radni nalozi", "nalozi.fxml", EnumSet.of(Uloga.ADMIN, Uloga.DISPECER)),
    RASPORED("Raspored majstora", "raspored.fxml", EnumSet.of(Uloga.ADMIN, Uloga.DISPECER)),
    KUPCI("Kupci i uređaji", "kupci.fxml", EnumSet.of(Uloga.ADMIN, Uloga.DISPECER)),
    MAJSTORI("Majstori", "majstori.fxml", EnumSet.of(Uloga.ADMIN)),
    KORISNICI("Korisnici", "korisnici.fxml", EnumSet.of(Uloga.ADMIN)),
    NOTIFIKACIJE("Notifikacije", "notifikacije.fxml", EnumSet.allOf(Uloga.class)),
    POSTAVKE("Postavke", "postavke.fxml", EnumSet.allOf(Uloga.class));

    private final String naslov;
    private final String fxml;
    private final Set<Uloga> uloge;

    Ekran(String naslov, String fxml, Set<Uloga> uloge) {
        this.naslov = naslov;
        this.fxml = fxml;
        this.uloge = uloge;
    }

    public String getNaslov() { return naslov; }
    public String getFxml() { return fxml; }

    public boolean dozvoljen(Uloga u) {
        return uloge.contains(u);
    }

    public static Ekran pocetni(Uloga u) {
        return switch (u) {
            case ADMIN, DISPECER -> NALOZI;
            case MAJSTOR -> NOTIFIKACIJE;
        };
    }
}
