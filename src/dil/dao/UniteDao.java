package dil.dao;

import dil.Secim;
import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class UniteDao {
    /** aranan boşsa hepsi listelenir. */
    public DefaultTableModel listele(String aranan) throws SQLException {
        String kalip = "%" + aranan + "%";
        return Veritabani.tablo("""
                SELECT u.uniteId AS "No", k.kursAdi AS "Kurs", u.siraNo AS "Sıra", u.baslik AS "Başlık",
                       s.seviyeKodu AS "Seviye"
                FROM unite u
                JOIN kurs k ON k.kursId = u.kursId
                JOIN seviye s ON s.seviyeId = u.seviyeId
                WHERE arama_metni(u.baslik) LIKE arama_metni(?) OR arama_metni(k.kursAdi) LIKE arama_metni(?) OR arama_metni(s.seviyeKodu) LIKE arama_metni(?)
                ORDER BY k.kursId, u.siraNo""", kalip, kalip, kalip);
    }

    public List<Secim> secimler() throws SQLException {
        return Veritabani.secimler("""
                SELECT u.uniteId, k.kursAdi || ' / ' || u.baslik
                FROM unite u JOIN kurs k ON k.kursId = u.kursId ORDER BY k.kursId, u.siraNo""");
    }

    public List<Secim> seviyeler() throws SQLException {
        return Veritabani.secimler("SELECT seviyeId, seviyeKodu || ' - ' || aciklama FROM seviye ORDER BY seviyeId");
    }

    /** siraNo, baslik, kursId, seviyeId */
    public Object[] bul(int id) throws SQLException {
        return Veritabani.satirlar("SELECT siraNo, baslik, kursId, seviyeId FROM unite WHERE uniteId = ?", id).get(0);
    }

    public void ekle(int siraNo, String baslik, int kursId, int seviyeId) throws SQLException {
        Veritabani.calistir("INSERT INTO unite (siraNo, baslik, kursId, seviyeId) VALUES (?, ?, ?, ?)",
                siraNo, baslik, kursId, seviyeId);
    }

    public void guncelle(int id, int siraNo, String baslik, int seviyeId) throws SQLException {
        Veritabani.calistir("UPDATE unite SET siraNo = ?, baslik = ?, seviyeId = ? WHERE uniteId = ?",
                siraNo, baslik, seviyeId, id);
    }

    public void sil(int id) throws SQLException {
        Veritabani.calistir("DELETE FROM unite WHERE uniteId = ?", id);
    }
}
