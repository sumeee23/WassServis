package ba.wass.servis.model;

import java.time.LocalDateTime;

public class Kupac {
    private int id;
    private String ime;
    private String prezime;
    private String telefon;
    private String email;
    private String adresa;
    private String grad;
    private String napomena;
    private LocalDateTime kreiran;

    public String getPunoIme() {
        return ime + " " + prezime;
    }

    public String getPunaAdresa() {
        return adresa + ", " + grad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }
    public String getPrezime() { return prezime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAdresa() { return adresa; }
    public void setAdresa(String adresa) { this.adresa = adresa; }
    public String getGrad() { return grad; }
    public void setGrad(String grad) { this.grad = grad; }
    public String getNapomena() { return napomena; }
    public void setNapomena(String napomena) { this.napomena = napomena; }
    public LocalDateTime getKreiran() { return kreiran; }
    public void setKreiran(LocalDateTime kreiran) { this.kreiran = kreiran; }

    @Override
    public String toString() {
        return getPunoIme() + " – " + (grad == null ? "" : grad);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Kupac k && k.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
