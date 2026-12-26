CREATE TABLE IF NOT EXISTS korisnik (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    ime             VARCHAR(50)  NOT NULL,
    prezime         VARCHAR(50)  NOT NULL,
    korisnicko_ime  VARCHAR(50)  NOT NULL UNIQUE,
    lozinka_hash    VARCHAR(100) NOT NULL,
    uloga           VARCHAR(20)  NOT NULL,
    email           VARCHAR(100),
    telefon         VARCHAR(30),
    aktivan         BOOLEAN      NOT NULL DEFAULT TRUE,
    kreiran         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_korisnik_uloga CHECK (uloga IN ('ADMIN', 'DISPECER', 'MAJSTOR'))
);

CREATE TABLE IF NOT EXISTS majstor (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    korisnik_id     INT          NOT NULL UNIQUE,
    specijalnost    VARCHAR(100),
    grad            VARCHAR(50),
    dostupan        BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_majstor_korisnik FOREIGN KEY (korisnik_id) REFERENCES korisnik (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS kupac (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    ime             VARCHAR(50)  NOT NULL,
    prezime         VARCHAR(50)  NOT NULL,
    telefon         VARCHAR(30)  NOT NULL,
    email           VARCHAR(100),
    adresa          VARCHAR(150) NOT NULL,
    grad            VARCHAR(50)  NOT NULL,
    napomena        VARCHAR(500),
    kreiran         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS uredjaj (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    kupac_id        INT          NOT NULL,
    vrsta           VARCHAR(50)  NOT NULL,
    proizvodjac     VARCHAR(50),
    model           VARCHAR(80)  NOT NULL,
    serijski_broj   VARCHAR(60)  NOT NULL UNIQUE,
    datum_ugradnje  DATE,
    garancija_do    DATE,
    napomena        VARCHAR(500),
    CONSTRAINT fk_uredjaj_kupac FOREIGN KEY (kupac_id) REFERENCES kupac (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS kategorija_dijela (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    naziv           VARCHAR(60)  NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS dio (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    sifra           VARCHAR(30)    NOT NULL UNIQUE,
    naziv           VARCHAR(100)   NOT NULL,
    kategorija_id   INT,
    cijena          DECIMAL(10, 2) NOT NULL DEFAULT 0,
    kolicina        INT            NOT NULL DEFAULT 0,
    min_zaliha      INT            NOT NULL DEFAULT 0,
    jedinica        VARCHAR(10)    NOT NULL DEFAULT 'kom',
    CONSTRAINT fk_dio_kategorija FOREIGN KEY (kategorija_id) REFERENCES kategorija_dijela (id) ON DELETE SET NULL,
    CONSTRAINT chk_dio_kolicina CHECK (kolicina >= 0),
    CONSTRAINT chk_dio_cijena CHECK (cijena >= 0)
);

CREATE TABLE IF NOT EXISTS radni_nalog (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    kupac_id        INT           NOT NULL,
    uredjaj_id      INT,
    tip             VARCHAR(20)   NOT NULL,
    opis            VARCHAR(1000) NOT NULL,
    hitnost         VARCHAR(20)   NOT NULL DEFAULT 'NORMALNA',
    status          VARCHAR(20)   NOT NULL DEFAULT 'NOVI',
    termin          DATETIME,
    majstor_id      INT,
    kreirao_id      INT,
    kreiran         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    zapoceto        DATETIME,
    zavrseno        DATETIME,
    izvjestaj       VARCHAR(2000),
    trajanje_min    INT,
    ocjena          INT,
    komentar_kupca  VARCHAR(1000),
    CONSTRAINT fk_nalog_kupac   FOREIGN KEY (kupac_id)   REFERENCES kupac (id),
    CONSTRAINT fk_nalog_uredjaj FOREIGN KEY (uredjaj_id) REFERENCES uredjaj (id) ON DELETE SET NULL,
    CONSTRAINT fk_nalog_majstor FOREIGN KEY (majstor_id) REFERENCES majstor (id) ON DELETE SET NULL,
    CONSTRAINT fk_nalog_kreirao FOREIGN KEY (kreirao_id) REFERENCES korisnik (id) ON DELETE SET NULL,
    CONSTRAINT chk_nalog_tip     CHECK (tip IN ('KVAR', 'INSTALACIJA')),
    CONSTRAINT chk_nalog_hitnost CHECK (hitnost IN ('NISKA', 'NORMALNA', 'VISOKA', 'HITNA')),
    CONSTRAINT chk_nalog_status  CHECK (status IN ('NOVI', 'DODIJELJEN', 'U_RADU', 'ZAVRSEN', 'OTKAZAN')),
    CONSTRAINT chk_nalog_ocjena  CHECK (ocjena IS NULL OR (ocjena BETWEEN 1 AND 5)),
    CONSTRAINT chk_nalog_trajanje CHECK (trajanje_min IS NULL OR trajanje_min >= 0)
);

CREATE TABLE IF NOT EXISTS utroseni_dio (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nalog_id        INT            NOT NULL,
    dio_id          INT            NOT NULL,
    kolicina        INT            NOT NULL,
    cijena          DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_utroseni_nalog FOREIGN KEY (nalog_id) REFERENCES radni_nalog (id) ON DELETE CASCADE,
    CONSTRAINT fk_utroseni_dio   FOREIGN KEY (dio_id)   REFERENCES dio (id),
    CONSTRAINT chk_utroseni_kolicina CHECK (kolicina > 0)
);

CREATE TABLE IF NOT EXISTS notifikacija (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    korisnik_id     INT,
    uloga           VARCHAR(20),
    tip             VARCHAR(30)  NOT NULL,
    poruka          VARCHAR(500) NOT NULL,
    kljuc           VARCHAR(100),
    procitana       BOOLEAN      NOT NULL DEFAULT FALSE,
    kreirana        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifikacija_korisnik FOREIGN KEY (korisnik_id) REFERENCES korisnik (id) ON DELETE CASCADE
);
