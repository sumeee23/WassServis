package ba.wass.servis.model;

import java.time.LocalDateTime;

public class Korisnik {
    private int id;
    private String ime;
    private String prezime;
    private String korisnickoIme;
    private String lozinkaHash;
    private Uloga uloga;
    private String email;
    private String telefon;
    private boolean aktivan = true;
    private LocalDateTime kreiran;

    public Korisnik() {
    }

    public Korisnik(String ime, String prezime, String korisnickoIme, Uloga uloga) {
        this.ime = ime;
        this.prezime = prezime;
        this.korisnickoIme = korisnickoIme;
        this.uloga = uloga;
    }

    public String getPunoIme() {
        return ime + " " + prezime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }
    public String getPrezime() { return prezime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }
    public String getKorisnickoIme() { return korisnickoIme; }
    public void setKorisnickoIme(String korisnickoIme) { this.korisnickoIme = korisnickoIme; }
    public String getLozinkaHash() { return lozinkaHash; }
    public void setLozinkaHash(String lozinkaHash) { this.lozinkaHash = lozinkaHash; }
    public Uloga getUloga() { return uloga; }
    public void setUloga(Uloga uloga) { this.uloga = uloga; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public boolean isAktivan() { return aktivan; }
    public void setAktivan(boolean aktivan) { this.aktivan = aktivan; }
    public LocalDateTime getKreiran() { return kreiran; }
    public void setKreiran(LocalDateTime kreiran) { this.kreiran = kreiran; }

    @Override
    public String toString() {
        return getPunoIme() + " (" + korisnickoIme + ")";
    }
}
