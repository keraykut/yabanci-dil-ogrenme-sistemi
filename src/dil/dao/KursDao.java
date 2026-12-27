package dil.dao;

import dil.Secim;
import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class KursDao {
    /** aranan boşsa hepsi listelenir. */
    public DefaultTableModel listele(String aranan) throws SQLException {
        String kalip = "%" + aranan + "%";
        return Veritabani.tablo("""
                SELECT kursId AS "No", kursAdi AS "Kurs", kaynakDil AS "Kaynak dil", hedefDil AS "Hedef dil",
                       uniteSayisi AS "Ünite", dersSayisi AS "Ders", ogrenciSayisi AS "Öğrenci"
                FROM v_kurs_ozet WHERE arama_metni(kursAdi) LIKE arama_metni(?) OR arama_metni(kaynakDil) LIKE arama_metni(?) OR arama_metni(hedefDil) LIKE arama_metni(?)
                ORDER BY kursId""", kalip, kalip, kalip);
    }

    public List<Secim> secimler() throws SQLException {
        return Veritabani.secimler("SELECT kursId, kursAdi FROM kurs ORDER BY kursId");
    }

    /** kursAdi, kaynakDilId, hedefDilId */
    public Object[] bul(int id) throws SQLException {
        return Veritabani.satirlar("SELECT kursAdi, kaynakDilId, hedefDilId FROM kurs WHERE kursId = ?", id).get(0);
    }

    public void ekle(String ad, int kaynakDilId, int hedefDilId, int adminId) throws SQLException {
        Veritabani.calistir("INSERT INTO kurs (kursAdi, kaynakDilId, hedefDilId, adminId) VALUES (?, ?, ?, ?)",
                ad, kaynakDilId, hedefDilId, adminId);
    }

    public void guncelle(int id, String ad, int kaynakDilId, int hedefDilId) throws SQLException {
        Veritabani.calistir("UPDATE kurs SET kursAdi = ?, kaynakDilId = ?, hedefDilId = ? WHERE kursId = ?",
                ad, kaynakDilId, hedefDilId, id);
    }

    public void sil(int id) throws SQLException {
        Veritabani.calistir("DELETE FROM kurs WHERE kursId = ?", id);
    }
}
