package ba.wass.servis.model;

public enum Uloga {
    ADMIN("Administrator"),
    DISPECER("Dispečer"),
    MAJSTOR("Majstor");

    private final String naziv;

    Uloga(String naziv) {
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
