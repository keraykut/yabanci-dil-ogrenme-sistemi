-- Fonksiyonlar ve stored procedure'ler

-- Cevap karşılaştırması: baştaki/sondaki boşluk ve büyük-küçük harf önemsiz.
-- Collation açıkça verilir; Türkçe yerelde 'I' harfi 'ı' olur ve "I am" ile "i am" eşleşmezdi.
CREATE OR REPLACE FUNCTION sadelestir(metin TEXT) RETURNS TEXT AS $$
    SELECT lower(trim(metin) COLLATE "en-x-icu");
$$ LANGUAGE sql IMMUTABLE;

-- Arama kutuları için: büyük-küçük harf ve Türkçe karakter farkı önemsiz.
-- "ingilizce" yazınca "İngilizce", "isil" yazınca "Işıl" da bulunur; sonuç sunucunun yerel ayarına bağlı değildir.
CREATE OR REPLACE FUNCTION arama_metni(metin TEXT) RETURNS TEXT AS $$
    SELECT lower(translate(metin, 'İIıŞşĞğÜüÖöÇç', 'iiissgguuoocc') COLLATE "en-x-icu");
$$ LANGUAGE sql IMMUTABLE;

-- Doğru e-posta ve şifrede tek satır, yanlışta boş sonuç döner.
-- tip: ADMIN (tam yetki), EDITOR (yalnızca içerik) ya da OGRENCI
CREATE OR REPLACE FUNCTION giris_yap(p_email TEXT, p_sifre TEXT)
RETURNS TABLE (id INTEGER, adSoyad TEXT, tip TEXT) AS $$
    SELECT k.kullaniciId, k.ad || ' ' || k.soyad,
           CASE WHEN a.yetki = 'tam' THEN 'ADMIN' WHEN a.yetki = 'icerik' THEN 'EDITOR' ELSE 'OGRENCI' END
    FROM kullanici k
    LEFT JOIN admin a   ON a.adminId = k.kullaniciId
    LEFT JOIN ogrenci o ON o.ogrenciId = k.kullaniciId
    WHERE k.email = sadelestir(p_email)
      AND k.sifre = crypt(p_sifre, k.sifre)
      AND (a.adminId IS NOT NULL OR o.ogrenciId IS NOT NULL);
$$ LANGUAGE sql;

-- Öğrenci iki tabloya birden yazılır; biri başarısız olursa ikisi de geri alınır.
CREATE OR REPLACE PROCEDURE ogrenci_ekle(
    p_ad TEXT, p_soyad TEXT, p_email TEXT, p_sifre TEXT, p_anaDilId INTEGER) AS $$
DECLARE
    v_id INTEGER;
BEGIN
    IF length(p_sifre) < 6 THEN
        RAISE EXCEPTION 'Şifre en az 6 karakter olmalı.';
    END IF;
    INSERT INTO kullanici (ad, soyad, email, sifre)
    VALUES (trim(p_ad), trim(p_soyad), sadelestir(p_email), crypt(p_sifre, gen_salt('bf')))
    RETURNING kullaniciId INTO v_id;
    INSERT INTO ogrenci (ogrenciId, anaDilId) VALUES (v_id, p_anaDilId);
END;
$$ LANGUAGE plpgsql;

-- Yönetici ya da içerik editörü ekler (p_yetki: 'tam' ya da 'icerik').
CREATE OR REPLACE PROCEDURE yonetici_ekle(
    p_ad TEXT, p_soyad TEXT, p_email TEXT, p_sifre TEXT, p_yetki TEXT) AS $$
DECLARE
    v_id INTEGER;
BEGIN
    IF length(p_sifre) < 6 THEN
        RAISE EXCEPTION 'Şifre en az 6 karakter olmalı.';
    END IF;
    INSERT INTO kullanici (ad, soyad, email, sifre)
    VALUES (trim(p_ad), trim(p_soyad), sadelestir(p_email), crypt(p_sifre, gen_salt('bf')))
    RETURNING kullaniciId INTO v_id;
    INSERT INTO admin (adminId, yetki) VALUES (v_id, p_yetki);
END;
$$ LANGUAGE plpgsql;

-- Öğrencinin son cevaplarını sayar, XP'yi hesaplar ve dersi tamamlandı olarak yazar.
-- Kursun toplam XP'si, seri ve rozetler buradan sonra trigger ile güncellenir.
CREATE OR REPLACE PROCEDURE ders_tamamla(p_ogrenciId INTEGER, p_dersId INTEGER) AS $$
DECLARE
    v_soru  INTEGER;
    v_cevap INTEGER;
    v_dogru INTEGER;
    v_puan  INTEGER;
BEGIN
    IF EXISTS (SELECT 1 FROM dersTamamlama
               WHERE ogrenciId = p_ogrenciId AND dersId = p_dersId) THEN
        RAISE EXCEPTION 'Bu ders zaten tamamlanmış.';
    END IF;

    SELECT count(*) INTO v_soru FROM alistirma WHERE dersId = p_dersId;
    IF v_soru = 0 THEN
        RAISE EXCEPTION 'Bu derste henüz alıştırma yok.';
    END IF;

    -- Aynı soru birden çok kez cevaplandıysa yalnızca sonuncusu sayılır
    SELECT count(*), count(*) FILTER (WHERE c.dogruMu) INTO v_cevap, v_dogru
    FROM ogrenciCevap c
    WHERE c.cevapId IN (SELECT max(c2.cevapId)
                        FROM ogrenciCevap c2 JOIN alistirma a ON a.alistirmaId = c2.alistirmaId
                        WHERE c2.ogrenciId = p_ogrenciId AND a.dersId = p_dersId
                        GROUP BY c2.alistirmaId);
    IF v_cevap < v_soru THEN
        RAISE EXCEPTION 'Önce bütün alıştırmaları cevaplayın (% / %).', v_cevap, v_soru;
    END IF;

    SELECT kazanilacakPuan INTO v_puan FROM ders WHERE dersId = p_dersId;
    INSERT INTO dersTamamlama (ogrenciId, dersId, dogruSayisi, yanlisSayisi, kazanilanXP)
    VALUES (p_ogrenciId, p_dersId, v_dogru, v_soru - v_dogru, v_puan * v_dogru / v_soru);
END;
$$ LANGUAGE plpgsql;
