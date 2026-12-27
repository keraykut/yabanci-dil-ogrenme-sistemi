-- Trigger'lar

-- 1) Cevabın doğruluğunu uygulama değil veritabanı belirler.
CREATE OR REPLACE FUNCTION cevap_kontrol() RETURNS TRIGGER AS $$
BEGIN
    IF NOT EXISTS (SELECT 1
                   FROM alistirma a
                   JOIN ders d  ON d.dersId = a.dersId
                   JOIN unite u ON u.uniteId = d.uniteId
                   JOIN kayit k ON k.kursId = u.kursId
                   WHERE a.alistirmaId = NEW.alistirmaId AND k.ogrenciId = NEW.ogrenciId) THEN
        RAISE EXCEPTION 'Öğrenci bu kursa kayıtlı değil.';
    END IF;

    NEW.dogruMu := EXISTS (SELECT 1 FROM alistirmaSecenek s
                           WHERE s.alistirmaId = NEW.alistirmaId AND s.dogruMu
                             AND sadelestir(s.secenekMetni) = sadelestir(NEW.verilenCevap));
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_cevap_kontrol
BEFORE INSERT ON ogrenciCevap
FOR EACH ROW EXECUTE FUNCTION cevap_kontrol();

-- 2) Sistemde her zaman en az bir tam yetkili yönetici kalır.
CREATE OR REPLACE FUNCTION son_yonetici_kontrol() RETURNS TRIGGER AS $$
BEGIN
    IF OLD.yetki = 'tam' AND (TG_OP = 'DELETE' OR NEW.yetki <> 'tam')
       AND NOT EXISTS (SELECT 1 FROM admin WHERE yetki = 'tam' AND adminId <> OLD.adminId) THEN
        RAISE EXCEPTION 'Son tam yetkili yönetici silinemez ya da yetkisi düşürülemez.';
    END IF;
    IF TG_OP = 'DELETE' THEN RETURN OLD; END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_son_yonetici
BEFORE UPDATE OR DELETE ON admin
FOR EACH ROW EXECUTE FUNCTION son_yonetici_kontrol();

-- 3) Ders tamamlanınca: kurs XP'si, günlük seri, rozetler.
CREATE OR REPLACE FUNCTION ders_tamamlandi() RETURNS TRIGGER AS $$
DECLARE
    v_kursId   INTEGER;
    v_sonGun   DATE;
    v_xp       INTEGER;
    v_dersler  INTEGER;
    v_enUzun   INTEGER;
BEGIN
    SELECT u.kursId INTO v_kursId
    FROM ders d JOIN unite u ON u.uniteId = d.uniteId
    WHERE d.dersId = NEW.dersId;

    UPDATE kayit SET toplamXP = toplamXP + NEW.kazanilanXP
    WHERE ogrenciId = NEW.ogrenciId AND kursId = v_kursId;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Öğrenci bu kursa kayıtlı değil.';
    END IF;

    -- Seri: dün de çalıştıysa artar, bugün zaten çalıştıysa değişmez, ara verdiyse 1'den başlar
    SELECT max(tarih)::DATE INTO v_sonGun
    FROM dersTamamlama WHERE ogrenciId = NEW.ogrenciId AND dersId <> NEW.dersId AND tarih <= NEW.tarih;

    IF v_sonGun IS NULL OR v_sonGun < NEW.tarih::DATE - 1 THEN
        UPDATE ogrenci SET mevcutSeri = 1, enUzunSeri = GREATEST(enUzunSeri, 1)
        WHERE ogrenciId = NEW.ogrenciId;
    ELSIF v_sonGun = NEW.tarih::DATE - 1 THEN
        UPDATE ogrenci SET mevcutSeri = mevcutSeri + 1,
                           enUzunSeri = GREATEST(enUzunSeri, mevcutSeri + 1)
        WHERE ogrenciId = NEW.ogrenciId;
    END IF;

    SELECT sum(toplamXP) INTO v_xp FROM kayit WHERE ogrenciId = NEW.ogrenciId;
    SELECT count(*) INTO v_dersler FROM dersTamamlama WHERE ogrenciId = NEW.ogrenciId;
    SELECT enUzunSeri INTO v_enUzun FROM ogrenci WHERE ogrenciId = NEW.ogrenciId;

    INSERT INTO ogrenciRozet (ogrenciId, rozetId, kazanmaTarihi)
    SELECT NEW.ogrenciId, r.rozetId, NEW.tarih::DATE
    FROM rozet r
    WHERE (r.kosulTipi = 'XP'   AND v_xp      >= r.esikDeger)
       OR (r.kosulTipi = 'DERS' AND v_dersler >= r.esikDeger)
       OR (r.kosulTipi = 'SERI' AND v_enUzun  >= r.esikDeger)
    ON CONFLICT DO NOTHING;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_ders_tamamlandi
AFTER INSERT ON dersTamamlama
FOR EACH ROW EXECUTE FUNCTION ders_tamamlandi();
