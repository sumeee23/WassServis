package ba.wass.servis.model;

import java.time.LocalDate;

public class Uredjaj {
    private int id;
    private int kupacId;
    private String kupacNaziv;
    private String vrsta;
    private String proizvodjac;
    private String model;
    private String serijskiBroj;
    private LocalDate datumUgradnje;
    private LocalDate garancijaDo;
    private String napomena;

    public boolean isPodGarancijom(LocalDate dan) {
        return garancijaDo != null && !dan.isAfter(garancijaDo);
    }

    public boolean garancijaIsticeZa(int dana, LocalDate danas) {
        return isPodGarancijom(danas) && !garancijaDo.isAfter(danas.plusDays(dana));
    }

    public String statusGarancije(LocalDate danas) {
        if (garancijaDo == null) {
            return "Bez garancije";
        }
        if (!isPodGarancijom(danas)) {
            return "Istekla";
        }
        if (garancijaIsticeZa(30, danas)) {
            return "Ističe uskoro";
        }
        return "Važeća";
    }

    public String getOpis() {
        StringBuilder sb = new StringBuilder();
        if (vrsta != null) sb.append(vrsta).append(' ');
        if (proizvodjac != null && !proizvodjac.isBlank()) sb.append(proizvodjac).append(' ');
        sb.append(model).append(" (SN: ").append(serijskiBroj).append(')');
        return sb.toString();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKupacId() { return kupacId; }
    public void setKupacId(int kupacId) { this.kupacId = kupacId; }
    public String getKupacNaziv() { return kupacNaziv; }
    public void setKupacNaziv(String kupacNaziv) { this.kupacNaziv = kupacNaziv; }
    public String getVrsta() { return vrsta; }
    public void setVrsta(String vrsta) { this.vrsta = vrsta; }
    public String getProizvodjac() { return proizvodjac; }
    public void setProizvodjac(String proizvodjac) { this.proizvodjac = proizvodjac; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getSerijskiBroj() { return serijskiBroj; }
    public void setSerijskiBroj(String serijskiBroj) { this.serijskiBroj = serijskiBroj; }
    public LocalDate getDatumUgradnje() { return datumUgradnje; }
    public void setDatumUgradnje(LocalDate datumUgradnje) { this.datumUgradnje = datumUgradnje; }
    public LocalDate getGarancijaDo() { return garancijaDo; }
    public void setGarancijaDo(LocalDate garancijaDo) { this.garancijaDo = garancijaDo; }
    public String getNapomena() { return napomena; }
    public void setNapomena(String napomena) { this.napomena = napomena; }

    @Override
    public String toString() {
        return getOpis();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Uredjaj u && u.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
