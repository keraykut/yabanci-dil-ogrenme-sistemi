package dil.dao;

import dil.Secim;
import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

/** Öğrenci ekranının işlemleri: kursa kayıt, ders çözme, profil. */
public class OgrenmeDao {
    public record Soru(int id, String metin, String tip) {
    }

    public DefaultTableModel kurslarim(int ogrenciId) throws SQLException {
        return Veritabani.tablo("""
                SELECT kursId AS "No", kursAdi AS "Kurs", tamamlanan || ' / ' || toplamDers AS "Ders",
                       '%' || yuzde AS "İlerleme", toplamXP AS "XP"
                FROM v_ilerleme WHERE ogrenciId = ? ORDER BY kursId""", ogrenciId);
    }

    public DefaultTableModel dersler(int ogrenciId, int kursId) throws SQLException {
        return Veritabani.tablo("""
                SELECT d.dersId AS "No", u.baslik AS "Ünite", d.baslik AS "Ders", d.kazanilacakPuan AS "Puan",
                       CASE WHEN t.dersId IS NULL THEN 'Bekliyor'
                            ELSE 'Tamamlandı (' || t.kazanilanXP || ' XP)' END AS "Durum"
                FROM ders d
                JOIN unite u ON u.uniteId = d.uniteId
                LEFT JOIN dersTamamlama t ON t.dersId = d.dersId AND t.ogrenciId = ?
                WHERE u.kursId = ? ORDER BY u.siraNo, d.siraNo""", ogrenciId, kursId);
    }

    public List<Secim> kayitliOlmadigiKurslar(int ogrenciId) throws SQLException {
        return Veritabani.secimler("""
                SELECT kursId, kursAdi FROM kurs
                WHERE kursId NOT IN (SELECT kursId FROM kayit WHERE ogrenciId = ?) ORDER BY kursId""", ogrenciId);
    }

    public void kursaKaydol(int ogrenciId, int kursId) throws SQLException {
        Veritabani.calistir("INSERT INTO kayit (ogrenciId, kursId) VALUES (?, ?)", ogrenciId, kursId);
    }

    public List<Soru> sorular(int dersId) throws SQLException {
        return Veritabani.satirlar("""
                        SELECT a.alistirmaId, a.soruMetni, t.tipAdi
                        FROM alistirma a JOIN alistirmaTipi t ON t.tipId = a.tipId
                        WHERE a.dersId = ? ORDER BY a.siraNo""", dersId)
                .stream().map(s -> new Soru((Integer) s[0], (String) s[1], (String) s[2])).toList();
    }

    /** Cevabı kaydeder; doğru olup olmadığını trigger belirler. */
    public boolean cevapla(int ogrenciId, int alistirmaId, String cevap) throws SQLException {
        return (Boolean) Veritabani.satirlar("""
                INSERT INTO ogrenciCevap (ogrenciId, alistirmaId, verilenCevap) VALUES (?, ?, ?)
                RETURNING dogruMu""", ogrenciId, alistirmaId, cevap).get(0)[0];
    }

    /** Stored procedure'ü çağırır, kazanılan XP'yi döndürür. */
    public int dersiTamamla(int ogrenciId, int dersId) throws SQLException {
        Veritabani.calistir("CALL ders_tamamla(?, ?)", ogrenciId, dersId);
        return (Integer) Veritabani.satirlar(
                "SELECT kazanilanXP FROM dersTamamlama WHERE ogrenciId = ? AND dersId = ?", ogrenciId, dersId).get(0)[0];
    }

    /** toplamXP, dersSayisi, mevcutSeri, enUzunSeri */
    public Object[] ozet(int ogrenciId) throws SQLException {
        return Veritabani.satirlar("""
                SELECT toplamXP, dersSayisi, mevcutSeri, enUzunSeri
                FROM v_ogrenci_ozet WHERE ogrenciId = ?""", ogrenciId).get(0);
    }

    public DefaultTableModel rozetler(int ogrenciId) throws SQLException {
        return Veritabani.tablo("""
                SELECT r.rozetAdi AS "Rozet",
                       CASE r.kosulTipi WHEN 'XP' THEN r.esikDeger || ' XP topla'
                                        WHEN 'DERS' THEN r.esikDeger || ' ders tamamla'
                                        ELSE r.esikDeger || ' gün üst üste çalış' END AS "Koşul",
                       COALESCE(to_char(k.kazanmaTarihi, 'DD.MM.YYYY'), '-') AS "Kazanıldı"
                FROM rozet r
                LEFT JOIN ogrenciRozet k ON k.rozetId = r.rozetId AND k.ogrenciId = ?
                ORDER BY r.rozetId""", ogrenciId);
    }
}
