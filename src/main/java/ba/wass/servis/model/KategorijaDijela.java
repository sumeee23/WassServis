package ba.wass.servis.model;

public class KategorijaDijela {
    private int id;
    private String naziv;

    public KategorijaDijela() {
    }

    public KategorijaDijela(int id, String naziv) {
        this.id = id;
        this.naziv = naziv;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    @Override
    public String toString() {
        return naziv;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof KategorijaDijela k && k.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
