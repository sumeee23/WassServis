package ba.wass.servis.model;

import java.time.LocalDateTime;

public class Notifikacija {
    private int id;
    private Integer korisnikId;
    private Uloga uloga;
    private TipNotifikacije tip;
    private String poruka;
    private String kljuc;
    private boolean procitana;
    private LocalDateTime kreirana;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getKorisnikId() { return korisnikId; }
    public void setKorisnikId(Integer korisnikId) { this.korisnikId = korisnikId; }
    public Uloga getUloga() { return uloga; }
    public void setUloga(Uloga uloga) { this.uloga = uloga; }
    public TipNotifikacije getTip() { return tip; }
    public void setTip(TipNotifikacije tip) { this.tip = tip; }
    public String getPoruka() { return poruka; }
    public void setPoruka(String poruka) { this.poruka = poruka; }
    public String getKljuc() { return kljuc; }
    public void setKljuc(String kljuc) { this.kljuc = kljuc; }
    public boolean isProcitana() { return procitana; }
    public void setProcitana(boolean procitana) { this.procitana = procitana; }
    public LocalDateTime getKreirana() { return kreirana; }
    public void setKreirana(LocalDateTime kreirana) { this.kreirana = kreirana; }
}
