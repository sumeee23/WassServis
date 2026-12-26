package ba.wass.servis.model;

public class Majstor {
    private int id;
    private int korisnikId;
    private String ime;
    private String prezime;
    private String telefon;
    private String specijalnost;
    private String grad;
    private boolean dostupan = true;
    private boolean aktivan = true;

    public String getPunoIme() {
        return ime + " " + prezime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKorisnikId() { return korisnikId; }
    public void setKorisnikId(int korisnikId) { this.korisnikId = korisnikId; }
    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }
    public String getPrezime() { return prezime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getSpecijalnost() { return specijalnost; }
    public void setSpecijalnost(String specijalnost) { this.specijalnost = specijalnost; }
    public String getGrad() { return grad; }
    public void setGrad(String grad) { this.grad = grad; }
    public boolean isDostupan() { return dostupan; }
    public void setDostupan(boolean dostupan) { this.dostupan = dostupan; }
    public boolean isAktivan() { return aktivan; }
    public void setAktivan(boolean aktivan) { this.aktivan = aktivan; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getPunoIme());
        if (specijalnost != null && !specijalnost.isBlank()) {
            sb.append(" – ").append(specijalnost);
        }
        if (grad != null && !grad.isBlank()) {
            sb.append(" (").append(grad).append(')');
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Majstor m && m.id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
