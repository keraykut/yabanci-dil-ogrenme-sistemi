package dil.dao;

import dil.Secim;
import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class DersDao {
    /** aranan boşsa hepsi listelenir. */
    public DefaultTableModel listele(String aranan) throws SQLException {
        String kalip = "%" + aranan + "%";
        return Veritabani.tablo("""
                SELECT d.dersId AS "No", k.kursAdi AS "Kurs", u.baslik AS "Ünite", d.siraNo AS "Sıra",
                       d.baslik AS "Başlık", d.kazanilacakPuan AS "Puan"
                FROM ders d
                JOIN unite u ON u.uniteId = d.uniteId
                JOIN kurs k ON k.kursId = u.kursId
                WHERE arama_metni(d.baslik) LIKE arama_metni(?) OR arama_metni(u.baslik) LIKE arama_metni(?) OR arama_metni(k.kursAdi) LIKE arama_metni(?)
                ORDER BY k.kursId, u.siraNo, d.siraNo""", kalip, kalip, kalip);
    }

    public List<Secim> secimler() throws SQLException {
        return Veritabani.secimler("""
                SELECT d.dersId, k.kursAdi || ' / ' || u.baslik || ' / ' || d.baslik
                FROM ders d
                JOIN unite u ON u.uniteId = d.uniteId
                JOIN kurs k ON k.kursId = u.kursId
                ORDER BY k.kursId, u.siraNo, d.siraNo""");
    }

    /** siraNo, baslik, kazanilacakPuan, uniteId */
    public Object[] bul(int id) throws SQLException {
        return Veritabani.satirlar(
                "SELECT siraNo, baslik, kazanilacakPuan, uniteId FROM ders WHERE dersId = ?", id).get(0);
    }

    public void ekle(int siraNo, String baslik, int puan, int uniteId) throws SQLException {
        Veritabani.calistir("INSERT INTO ders (siraNo, baslik, kazanilacakPuan, uniteId) VALUES (?, ?, ?, ?)",
                siraNo, baslik, puan, uniteId);
    }

    public void guncelle(int id, int siraNo, String baslik, int puan) throws SQLException {
        Veritabani.calistir("UPDATE ders SET siraNo = ?, baslik = ?, kazanilacakPuan = ? WHERE dersId = ?",
                siraNo, baslik, puan, id);
    }

    public void sil(int id) throws SQLException {
        Veritabani.calistir("DELETE FROM ders WHERE dersId = ?", id);
    }
}
