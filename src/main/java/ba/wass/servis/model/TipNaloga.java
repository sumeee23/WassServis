package ba.wass.servis.model;

public enum TipNaloga {
    KVAR("Kvar / servis"),
    INSTALACIJA("Instalacija");

    private final String naziv;

    TipNaloga(String naziv) {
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
