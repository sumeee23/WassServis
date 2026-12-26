# WassServis

Desktop aplikacija za upravljanje servisom i instalacijama grijnih i rashladnih uređaja za
firmu **Wass.ba (Toplota d.o.o.), Zenica**. Semestralni projekat iz predmeta *Metode razvoja softvera*.

**Tim:** Sumejja Ćerim (vođa tima) · Ajla Bolić · Bakir Hrustić

**Trenutna verzija:** 0.6.0

## Status projekta

| Funkcionalnost | Status |
|---|---|
| Prijava, uloge, BCrypt lozinke, promjena lozinke | završeno |
| Korisnici i evidencija majstora | završeno |
| Kupci i njihovi uređaji (serijski broj, garancija) | završeno |
| Radni nalozi: kreiranje, dodjela, otkazivanje, ocjena kupca | završeno |
| Sedmični raspored majstora | završeno |
| Servisna historija uređaja | završeno |
| Obavještenja, svijetla i tamna tema | završeno |
| JUnit testovi i CI (GitHub Actions) | završeno |
| Ekran majstora i izvještaj o završenom poslu | planirano |
| Skladište dijelova | planirano |
| PDF dokumenti (zapisnik, mjesečni izvještaj, utrošak) | planirano |
| Kontrolna tabla s grafikonima | planirano |
| Globalna pretraga | planirano |
| Backup i vraćanje baze | planirano |

## Tehnologije

Java 25 · JavaFX 24 (FXML) · MySQL 8 (JDBC, DAO sloj) · jBCrypt · JUnit 5 + H2 · Maven · GitHub Actions

## Pokretanje

**Potrebno:** JDK 25, MySQL 8 i IntelliJ IDEA (Maven je već ugrađen).

1. Pokrenite MySQL server.
2. Otvorite projekat u IntelliJ-u i izaberite JDK 25.
3. Pokrenite klasu `Launcher` (`src/main/java/ba/wass/servis/Launcher.java`).
4. Na ekranu za prijavu kliknite **Postavke baze** i upišite MySQL korisnika i lozinku.

Baza `wassservis`, tabele i demo podaci kreiraju se automatski pri prvom pokretanju.

### Demo nalozi

| Korisničko ime | Lozinka | Uloga |
|---|---|---|
| `admin` | `admin123` | Administrator |
| `dispecer` | `dispecer123` | Dispečer |
| `ahmed`, `emir`, `haris`, `nermin` | `majstor123` | Majstor |

## Testovi

```bash
mvn test
```

Testovi koriste H2 bazu u memoriji, pa za njih nije potreban MySQL.

## Struktura

```
src/main/java/ba/wass/servis/
├── model/        entiteti i enumeracije
├── dao/          pristup bazi (SQL)
├── service/      poslovna pravila
├── controller/   JavaFX kontroleri
└── util/         konekcija, validacija, lozinke, teme
src/main/resources/   FXML ekrani, CSS, schema.sql, app.properties
src/test/java/        JUnit testovi
docs/diagrami/        ER i use case dijagram (PlantUML, planirani obim cijele aplikacije)
```
