package dil.dao;

import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class RaporDao {
    private static final Map<String, String> RAPORLAR = new LinkedHashMap<>();

    static {
        RAPORLAR.put("XP sıralaması", """
                SELECT rank() OVER (ORDER BY toplamXP DESC) AS "Sıra", adSoyad AS "Öğrenci", toplamXP AS "XP",
                       dersSayisi AS "Ders", rozetSayisi AS "Rozet", mevcutSeri AS "Seri", enUzunSeri AS "En uzun seri"
                FROM v_ogrenci_ozet ORDER BY toplamXP DESC, adSoyad""");
        RAPORLAR.put("Kurs özeti", """
                SELECT kursAdi AS "Kurs", dersSayisi AS "Ders", ogrenciSayisi AS "Öğrenci", ortalamaXP AS "Ortalama XP"
                FROM v_kurs_ozet ORDER BY ogrenciSayisi DESC, kursAdi""");
        RAPORLAR.put("Öğrenci ilerlemesi", """
                SELECT o.adSoyad AS "Öğrenci", i.kursAdi AS "Kurs", i.tamamlanan || ' / ' || i.toplamDers AS "Ders",
                       '%' || i.yuzde AS "İlerleme", i.toplamXP AS "XP"
                FROM v_ilerleme i JOIN v_ogrenci_ozet o ON o.ogrenciId = i.ogrenciId
                ORDER BY o.adSoyad, i.kursAdi""");
        RAPORLAR.put("En çok yanlış yapılan sorular", """
                SELECT kursAdi AS "Kurs", ders AS "Ders", soruMetni AS "Soru", cevapSayisi AS "Cevap",
                       '%' || yanlisYuzdesi AS "Yanlış"
                FROM v_zor_alistirmalar ORDER BY yanlisYuzdesi DESC, cevapSayisi DESC""");
        RAPORLAR.put("Hiç ders tamamlamayan öğrenciler", """
                SELECT k.ad || ' ' || k.soyad AS "Öğrenci", k.email AS "E-posta", k.kayitTarih AS "Kayıt tarihi"
                FROM ogrenci o JOIN kullanici k ON k.kullaniciId = o.ogrenciId
                WHERE NOT EXISTS (SELECT 1 FROM dersTamamlama t WHERE t.ogrenciId = o.ogrenciId)
                ORDER BY k.kayitTarih""");
    }

    public String[] adlar() {
        return RAPORLAR.keySet().toArray(new String[0]);
    }

    public DefaultTableModel calistir(String ad) throws SQLException {
        return Veritabani.tablo(RAPORLAR.get(ad));
    }
}
