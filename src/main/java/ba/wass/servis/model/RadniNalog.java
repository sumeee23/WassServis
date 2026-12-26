package ba.wass.servis.model;

import java.time.LocalDateTime;

public class RadniNalog {
    private int id;
    private int kupacId;
    private String kupacNaziv;
    private String kupacTelefon;
    private String adresa;
    private String grad;
    private Integer uredjajId;
    private String uredjajOpis;
    private TipNaloga tip = TipNaloga.KVAR;
    private String opis;
    private Hitnost hitnost = Hitnost.NORMALNA;
    private StatusNaloga status = StatusNaloga.NOVI;
    private LocalDateTime termin;
    private Integer majstorId;
    private String majstorNaziv;
    private Integer kreiraoId;
    private LocalDateTime kreiran;
    private LocalDateTime zapoceto;
    private LocalDateTime zavrseno;
    private String izvjestaj;
    private Integer trajanjeMin;
    private Integer ocjena;
    private String komentarKupca;

    public String getBroj() {
        return String.format("RN-%05d", id);
    }

    public String getPunaAdresa() {
        if (adresa == null) return "";
        return grad == null ? adresa : adresa + ", " + grad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKupacId() { return kupacId; }
    public void setKupacId(int kupacId) { this.kupacId = kupacId; }
    public String getKupacNaziv() { return kupacNaziv; }
    public void setKupacNaziv(String kupacNaziv) { this.kupacNaziv = kupacNaziv; }
    public String getKupacTelefon() { return kupacTelefon; }
    public void setKupacTelefon(String kupacTelefon) { this.kupacTelefon = kupacTelefon; }
    public String getAdresa() { return adresa; }
    public void setAdresa(String adresa) { this.adresa = adresa; }
    public String getGrad() { return grad; }
    public void setGrad(String grad) { this.grad = grad; }
    public Integer getUredjajId() { return uredjajId; }
    public void setUredjajId(Integer uredjajId) { this.uredjajId = uredjajId; }
    public String getUredjajOpis() { return uredjajOpis; }
    public void setUredjajOpis(String uredjajOpis) { this.uredjajOpis = uredjajOpis; }
    public TipNaloga getTip() { return tip; }
    public void setTip(TipNaloga tip) { this.tip = tip; }
    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }
    public Hitnost getHitnost() { return hitnost; }
    public void setHitnost(Hitnost hitnost) { this.hitnost = hitnost; }
    public StatusNaloga getStatus() { return status; }
    public void setStatus(StatusNaloga status) { this.status = status; }
    public LocalDateTime getTermin() { return termin; }
    public void setTermin(LocalDateTime termin) { this.termin = termin; }
    public Integer getMajstorId() { return majstorId; }
    public void setMajstorId(Integer majstorId) { this.majstorId = majstorId; }
    public String getMajstorNaziv() { return majstorNaziv; }
    public void setMajstorNaziv(String majstorNaziv) { this.majstorNaziv = majstorNaziv; }
    public Integer getKreiraoId() { return kreiraoId; }
    public void setKreiraoId(Integer kreiraoId) { this.kreiraoId = kreiraoId; }
    public LocalDateTime getKreiran() { return kreiran; }
    public void setKreiran(LocalDateTime kreiran) { this.kreiran = kreiran; }
    public LocalDateTime getZapoceto() { return zapoceto; }
    public void setZapoceto(LocalDateTime zapoceto) { this.zapoceto = zapoceto; }
    public LocalDateTime getZavrseno() { return zavrseno; }
    public void setZavrseno(LocalDateTime zavrseno) { this.zavrseno = zavrseno; }
    public String getIzvjestaj() { return izvjestaj; }
    public void setIzvjestaj(String izvjestaj) { this.izvjestaj = izvjestaj; }
    public Integer getTrajanjeMin() { return trajanjeMin; }
    public void setTrajanjeMin(Integer trajanjeMin) { this.trajanjeMin = trajanjeMin; }
    public Integer getOcjena() { return ocjena; }
    public void setOcjena(Integer ocjena) { this.ocjena = ocjena; }
    public String getKomentarKupca() { return komentarKupca; }
    public void setKomentarKupca(String komentarKupca) { this.komentarKupca = komentarKupca; }

    @Override
    public String toString() {
        return getBroj() + " – " + kupacNaziv;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof RadniNalog n && n.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
