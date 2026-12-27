-- Yabancı Dil Öğrenme Sistemi: tablolar
-- DİKKAT: Bu dosya tabloları silip baştan kurar. Yalnızca proje veritabanında çalıştırın.
DROP TABLE IF EXISTS ogrenciRozet, ogrenciCevap, dersTamamlama, kayit, rozet, alistirmaSecenek,
    alistirma, alistirmaTipi, ders, unite, kurs, seviye, ogrenci, admin, dil, kullanici CASCADE;

-- crypt() ve gen_salt() için (şifreler açık metin saklanmaz)
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE kullanici (
    kullaniciId SERIAL PRIMARY KEY,
    ad          VARCHAR(50)  NOT NULL CHECK (trim(ad) <> ''),
    soyad       VARCHAR(50)  NOT NULL CHECK (trim(soyad) <> ''),
    email       VARCHAR(120) NOT NULL UNIQUE CHECK (email LIKE '%_@_%._%'),
    sifre       VARCHAR(100) NOT NULL,           -- bcrypt özeti
    kayitTarih  DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE dil (
    dilId   SERIAL PRIMARY KEY,
    dilAdi  VARCHAR(50) NOT NULL UNIQUE,
    dilKodu VARCHAR(5)  NOT NULL UNIQUE
);

-- admin ve ogrenci, kullanici'nin alt tipleridir: birincil anahtarları aynı zamanda yabancı anahtar
CREATE TABLE admin (
    adminId INTEGER PRIMARY KEY REFERENCES kullanici(kullaniciId) ON DELETE CASCADE,
    -- tam: her şey · icerik: yalnızca kurs, ünite, ders ve alıştırma
    yetki   VARCHAR(30) NOT NULL DEFAULT 'icerik' CHECK (yetki IN ('tam', 'icerik'))
);

CREATE TABLE ogrenci (
    ogrenciId  INTEGER PRIMARY KEY REFERENCES kullanici(kullaniciId) ON DELETE CASCADE,
    anaDilId   INTEGER NOT NULL REFERENCES dil(dilId),
    mevcutSeri INTEGER NOT NULL DEFAULT 0 CHECK (mevcutSeri >= 0),
    enUzunSeri INTEGER NOT NULL DEFAULT 0,
    CHECK (enUzunSeri >= mevcutSeri)
);

CREATE TABLE seviye (
    seviyeId   SERIAL PRIMARY KEY,
    seviyeKodu VARCHAR(2) NOT NULL UNIQUE,
    aciklama   VARCHAR(100)
);

CREATE TABLE kurs (
    kursId      SERIAL PRIMARY KEY,
    kursAdi     VARCHAR(100) NOT NULL UNIQUE CHECK (trim(kursAdi) <> ''),
    kaynakDilId INTEGER NOT NULL REFERENCES dil(dilId),
    hedefDilId  INTEGER NOT NULL REFERENCES dil(dilId),
    adminId     INTEGER NOT NULL REFERENCES admin(adminId),
    CONSTRAINT kurs_diller_farkli CHECK (kaynakDilId <> hedefDilId)
);

-- İçerik zinciri (kurs > unite > ders > alistirma > secenek) birlikte silinir.
-- Öğrenci geçmişi olan içerik silinemez: kayit, dersTamamlama ve ogrenciCevap'ta CASCADE yok.
CREATE TABLE unite (
    uniteId  SERIAL PRIMARY KEY,
    siraNo   INTEGER NOT NULL CHECK (siraNo > 0),
    baslik   VARCHAR(100) NOT NULL CHECK (trim(baslik) <> ''),
    kursId   INTEGER NOT NULL REFERENCES kurs(kursId) ON DELETE CASCADE,
    seviyeId INTEGER NOT NULL REFERENCES seviye(seviyeId),
    UNIQUE (kursId, siraNo)
);

CREATE TABLE ders (
    dersId          SERIAL PRIMARY KEY,
    siraNo          INTEGER NOT NULL CHECK (siraNo > 0),
    baslik          VARCHAR(100) NOT NULL CHECK (trim(baslik) <> ''),
    kazanilacakPuan INTEGER NOT NULL CHECK (kazanilacakPuan > 0),
    uniteId         INTEGER NOT NULL REFERENCES unite(uniteId) ON DELETE CASCADE,
    UNIQUE (uniteId, siraNo)
);

CREATE TABLE alistirmaTipi (
    tipId  SERIAL PRIMARY KEY,
    tipAdi VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE alistirma (
    alistirmaId SERIAL PRIMARY KEY,
    siraNo      INTEGER NOT NULL CHECK (siraNo > 0),
    soruMetni   VARCHAR(500) NOT NULL CHECK (trim(soruMetni) <> ''),
    dersId      INTEGER NOT NULL REFERENCES ders(dersId) ON DELETE CASCADE,
    tipId       INTEGER NOT NULL REFERENCES alistirmaTipi(tipId),
    UNIQUE (dersId, siraNo)
);

-- Doğru cevap yalnızca burada durur. Çeviri ve boşluk doldurmada kabul edilen
-- cevaplar da birer satırdır (dogruMu = TRUE).
CREATE TABLE alistirmaSecenek (
    secenekId    SERIAL PRIMARY KEY,
    secenekMetni VARCHAR(200) NOT NULL CHECK (trim(secenekMetni) <> ''),
    dogruMu      BOOLEAN NOT NULL DEFAULT FALSE,
    alistirmaId  INTEGER NOT NULL REFERENCES alistirma(alistirmaId) ON DELETE CASCADE,
    UNIQUE (alistirmaId, secenekMetni)
);

CREATE TABLE rozet (
    rozetId   SERIAL PRIMARY KEY,
    rozetAdi  VARCHAR(50) NOT NULL UNIQUE,
    kosulTipi VARCHAR(10) NOT NULL CHECK (kosulTipi IN ('XP', 'SERI', 'DERS')),
    esikDeger INTEGER NOT NULL CHECK (esikDeger > 0)
);

CREATE TABLE kayit (
    ogrenciId   INTEGER REFERENCES ogrenci(ogrenciId) ON DELETE CASCADE,
    kursId      INTEGER REFERENCES kurs(kursId),
    kayitTarihi DATE NOT NULL DEFAULT CURRENT_DATE,
    toplamXP    INTEGER NOT NULL DEFAULT 0 CHECK (toplamXP >= 0),   -- trigger günceller
    PRIMARY KEY (ogrenciId, kursId)
);

CREATE TABLE dersTamamlama (
    ogrenciId    INTEGER REFERENCES ogrenci(ogrenciId) ON DELETE CASCADE,
    dersId       INTEGER REFERENCES ders(dersId),
    tarih        TIMESTAMP NOT NULL DEFAULT LOCALTIMESTAMP,
    dogruSayisi  INTEGER NOT NULL CHECK (dogruSayisi >= 0),
    yanlisSayisi INTEGER NOT NULL CHECK (yanlisSayisi >= 0),
    kazanilanXP  INTEGER NOT NULL CHECK (kazanilanXP >= 0),
    PRIMARY KEY (ogrenciId, dersId)
);

CREATE TABLE ogrenciCevap (
    cevapId      SERIAL PRIMARY KEY,
    ogrenciId    INTEGER NOT NULL REFERENCES ogrenci(ogrenciId) ON DELETE CASCADE,
    alistirmaId  INTEGER NOT NULL REFERENCES alistirma(alistirmaId),
    verilenCevap TEXT NOT NULL,
    dogruMu      BOOLEAN NOT NULL,               -- trigger hesaplar
    tarih        TIMESTAMP NOT NULL DEFAULT LOCALTIMESTAMP
);
CREATE INDEX idx_cevap_ogrenci ON ogrenciCevap (ogrenciId, alistirmaId);

CREATE TABLE ogrenciRozet (
    ogrenciId     INTEGER REFERENCES ogrenci(ogrenciId) ON DELETE CASCADE,
    rozetId       INTEGER REFERENCES rozet(rozetId),
    kazanmaTarihi DATE NOT NULL DEFAULT CURRENT_DATE,
    PRIMARY KEY (ogrenciId, rozetId)
);
