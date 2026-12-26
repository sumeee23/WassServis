package ba.wass.servis.model;

import java.math.BigDecimal;

public class Dio {
    private int id;
    private String sifra;
    private String naziv;
    private Integer kategorijaId;
    private String kategorijaNaziv;
    private BigDecimal cijena = BigDecimal.ZERO;
    private int kolicina;
    private int minZaliha;
    private String jedinica = "kom";

    public boolean isIspodMinimuma() {
        return kolicina < minZaliha;
    }

    public BigDecimal getVrijednostZalihe() {
        return cijena.multiply(BigDecimal.valueOf(kolicina));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSifra() { return sifra; }
    public void setSifra(String sifra) { this.sifra = sifra; }
    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }
    public Integer getKategorijaId() { return kategorijaId; }
    public void setKategorijaId(Integer kategorijaId) { this.kategorijaId = kategorijaId; }
    public String getKategorijaNaziv() { return kategorijaNaziv; }
    public void setKategorijaNaziv(String kategorijaNaziv) { this.kategorijaNaziv = kategorijaNaziv; }
    public BigDecimal getCijena() { return cijena; }
    public void setCijena(BigDecimal cijena) { this.cijena = cijena; }
    public int getKolicina() { return kolicina; }
    public void setKolicina(int kolicina) { this.kolicina = kolicina; }
    public int getMinZaliha() { return minZaliha; }
    public void setMinZaliha(int minZaliha) { this.minZaliha = minZaliha; }
    public String getJedinica() { return jedinica; }
    public void setJedinica(String jedinica) { this.jedinica = jedinica; }

    @Override
    public String toString() {
        return sifra + " – " + naziv + " (stanje: " + kolicina + " " + jedinica + ")";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Dio d && d.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
