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

## Tehnologije

Java 25 · JavaFX 24 (FXML) · MySQL 8 (JDBC, DAO sloj) · jBCrypt · JUnit 5 + H2 · Maven · GitHub Actions

## Pokretanje

Upalite MySQL, otvorite projekat u IntelliJ-u (JDK 25), pokrenite `Launcher`, pod **Postavke baze** ukucajte svoju MySQL lozinku i to je to, baza i demo podaci se naprave sami.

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
