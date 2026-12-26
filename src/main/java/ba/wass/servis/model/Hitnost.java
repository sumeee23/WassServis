package ba.wass.servis.model;

public enum Hitnost {
    NISKA("Niska"),
    NORMALNA("Normalna"),
    VISOKA("Visoka"),
    HITNA("Hitno");

    private final String naziv;

    Hitnost(String naziv) {
        this.naziv = naziv;
    }

    public String getNaziv() {
        return naziv;
    }

    @Override
    public String toString() {
        return naziv;
    }
}
