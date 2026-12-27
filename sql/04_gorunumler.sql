-- Raporlar ekranının ve öğrenci ekranının kullandığı görünümler

CREATE OR REPLACE VIEW v_ogrenci_ozet AS
SELECT o.ogrenciId, k.ad || ' ' || k.soyad AS adSoyad, d.dilAdi AS anaDil,
       COALESCE((SELECT sum(ky.toplamXP) FROM kayit ky WHERE ky.ogrenciId = o.ogrenciId), 0) AS toplamXP,
       (SELECT count(*) FROM dersTamamlama t WHERE t.ogrenciId = o.ogrenciId) AS dersSayisi,
       (SELECT count(*) FROM ogrenciRozet r WHERE r.ogrenciId = o.ogrenciId) AS rozetSayisi,
       -- Son ders dünden eskiyse seri bozulmuştur
       CASE WHEN (SELECT max(t.tarih)::DATE FROM dersTamamlama t WHERE t.ogrenciId = o.ogrenciId)
                 >= CURRENT_DATE - 1 THEN o.mevcutSeri ELSE 0 END AS mevcutSeri,
       o.enUzunSeri
FROM ogrenci o
JOIN kullanici k ON k.kullaniciId = o.ogrenciId
JOIN dil d ON d.dilId = o.anaDilId;

CREATE OR REPLACE VIEW v_kurs_ozet AS
SELECT ku.kursId, ku.kursAdi, kd.dilAdi AS kaynakDil, hd.dilAdi AS hedefDil,
       (SELECT count(*) FROM unite u WHERE u.kursId = ku.kursId) AS uniteSayisi,
       (SELECT count(*) FROM ders d JOIN unite u ON u.uniteId = d.uniteId
        WHERE u.kursId = ku.kursId) AS dersSayisi,
       (SELECT count(*) FROM kayit k WHERE k.kursId = ku.kursId) AS ogrenciSayisi,
       COALESCE((SELECT round(avg(k.toplamXP), 1) FROM kayit k WHERE k.kursId = ku.kursId), 0) AS ortalamaXP
FROM kurs ku
JOIN dil kd ON kd.dilId = ku.kaynakDilId
JOIN dil hd ON hd.dilId = ku.hedefDilId;

CREATE OR REPLACE VIEW v_ilerleme AS
SELECT k.ogrenciId, k.kursId, ku.kursAdi, k.kayitTarihi, k.toplamXP,
       count(t.dersId) AS tamamlanan, count(d.dersId) AS toplamDers,
       CASE WHEN count(d.dersId) = 0 THEN 0
            ELSE round(100.0 * count(t.dersId) / count(d.dersId)) END AS yuzde
FROM kayit k
JOIN kurs ku ON ku.kursId = k.kursId
LEFT JOIN unite u ON u.kursId = k.kursId
LEFT JOIN ders d ON d.uniteId = u.uniteId
LEFT JOIN dersTamamlama t ON t.dersId = d.dersId AND t.ogrenciId = k.ogrenciId
GROUP BY k.ogrenciId, k.kursId, ku.kursAdi, k.kayitTarihi, k.toplamXP;

CREATE OR REPLACE VIEW v_zor_alistirmalar AS
SELECT ku.kursAdi, d.baslik AS ders, a.soruMetni, count(*) AS cevapSayisi,
       round(100.0 * count(*) FILTER (WHERE NOT c.dogruMu) / count(*)) AS yanlisYuzdesi
FROM ogrenciCevap c
JOIN alistirma a ON a.alistirmaId = c.alistirmaId
JOIN ders d  ON d.dersId = a.dersId
JOIN unite u ON u.uniteId = d.uniteId
JOIN kurs ku ON ku.kursId = u.kursId
GROUP BY a.alistirmaId, ku.kursAdi, d.baslik, a.soruMetni
HAVING count(*) FILTER (WHERE NOT c.dogruMu) > 0;
