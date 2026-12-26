package ba.wass.servis.model;

public enum TipNotifikacije {
    NOVI_NALOG("Novi nalog"),
    NISKA_ZALIHA("Niska zaliha"),
    GARANCIJA("Garancija"),
    OPCENITO("Obavještenje");

    private final String naziv;

    TipNotifikacije(String naziv) {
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
