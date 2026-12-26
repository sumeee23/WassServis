package ba.wass.servis.model;

import java.math.BigDecimal;

public class UtroseniDio {
    private int id;
    private int nalogId;
    private int dioId;
    private String sifra;
    private String naziv;
    private String jedinica = "kom";
    private int kolicina;
    private BigDecimal cijena = BigDecimal.ZERO;

    public UtroseniDio() {
    }

    public UtroseniDio(Dio dio, int kolicina) {
        this.dioId = dio.getId();
        this.sifra = dio.getSifra();
        this.naziv = dio.getNaziv();
        this.jedinica = dio.getJedinica();
        this.cijena = dio.getCijena();
        this.kolicina = kolicina;
    }

    public BigDecimal getIznos() {
        return cijena.multiply(BigDecimal.valueOf(kolicina));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getNalogId() { return nalogId; }
    public void setNalogId(int nalogId) { this.nalogId = nalogId; }
    public int getDioId() { return dioId; }
    public void setDioId(int dioId) { this.dioId = dioId; }
    public String getSifra() { return sifra; }
    public void setSifra(String sifra) { this.sifra = sifra; }
    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }
    public String getJedinica() { return jedinica; }
    public void setJedinica(String jedinica) { this.jedinica = jedinica; }
    public int getKolicina() { return kolicina; }
    public void setKolicina(int kolicina) { this.kolicina = kolicina; }
    public BigDecimal getCijena() { return cijena; }
    public void setCijena(BigDecimal cijena) { this.cijena = cijena; }
}
