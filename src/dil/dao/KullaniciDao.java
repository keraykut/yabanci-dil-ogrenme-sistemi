package dil.dao;

import dil.Secim;
import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class KullaniciDao {
    /** tip: ADMIN, EDITOR ya da OGRENCI */
    public record Oturum(int id, String adSoyad, String tip) {
    }

    /** Bilgiler yanlışsa null döner. */
    public Oturum giris(String email, String sifre) throws SQLException {
        List<Object[]> s = Veritabani.satirlar("SELECT id, adSoyad, tip FROM giris_yap(?, ?)", email, sifre);
        if (s.isEmpty()) return null;
        return new Oturum((Integer) s.get(0)[0], (String) s.get(0)[1], (String) s.get(0)[2]);
    }

    public List<Secim> diller() throws SQLException {
        return Veritabani.secimler("SELECT dilId, dilAdi FROM dil ORDER BY dilId");
    }

    /** aranan boşsa hepsi listelenir. */
    public DefaultTableModel ogrenciler(String aranan) throws SQLException {
        String kalip = "%" + aranan + "%";
        return Veritabani.tablo("""
                SELECT o.ogrenciId AS "No", k.ad AS "Ad", k.soyad AS "Soyad", k.email AS "E-posta",
                       d.dilAdi AS "Ana dil", k.kayitTarih AS "Kayıt tarihi"
                FROM ogrenci o
                JOIN kullanici k ON k.kullaniciId = o.ogrenciId
                JOIN dil d ON d.dilId = o.anaDilId
                WHERE arama_metni(k.ad || ' ' || k.soyad) LIKE arama_metni(?) OR arama_metni(k.email) LIKE arama_metni(?) OR arama_metni(d.dilAdi) LIKE arama_metni(?)
                ORDER BY o.ogrenciId""", kalip, kalip, kalip);
    }

    /** ad, soyad, email, anaDilId */
    public Object[] ogrenci(int id) throws SQLException {
        return Veritabani.satirlar("""
                SELECT k.ad, k.soyad, k.email, o.anaDilId
                FROM kullanici k JOIN ogrenci o ON o.ogrenciId = k.kullaniciId
                WHERE k.kullaniciId = ?""", id).get(0);
    }

    public void ogrenciEkle(String ad, String soyad, String email, String sifre, int anaDilId) throws SQLException {
        Veritabani.calistir("CALL ogrenci_ekle(?, ?, ?, ?, ?)", ad, soyad, email, sifre, anaDilId);
    }

    public void ogrenciGuncelle(int id, String ad, String soyad, String email, int anaDilId) throws SQLException {
        Veritabani.islem(() -> {
            Veritabani.calistir("UPDATE kullanici SET ad = ?, soyad = ?, email = sadelestir(?) WHERE kullaniciId = ?",
                    ad, soyad, email, id);
            Veritabani.calistir("UPDATE ogrenci SET anaDilId = ? WHERE ogrenciId = ?", anaDilId, id);
        });
    }

    /** ogrenci satırı ve öğrencinin geçmişi ON DELETE CASCADE ile birlikte silinir. */
    public void ogrenciSil(int id) throws SQLException {
        Veritabani.calistir("DELETE FROM kullanici WHERE kullaniciId = ?", id);
    }

    /** aranan boşsa hepsi listelenir. */
    public DefaultTableModel yoneticiler(String aranan) throws SQLException {
        String kalip = "%" + aranan + "%";
        return Veritabani.tablo("""
                SELECT a.adminId AS "No", k.ad AS "Ad", k.soyad AS "Soyad", k.email AS "E-posta",
                       CASE a.yetki WHEN 'tam' THEN 'Tam yetki' ELSE 'İçerik editörü' END AS "Yetki",
                       (SELECT count(*) FROM kurs ku WHERE ku.adminId = a.adminId) AS "Kurs sayısı"
                FROM admin a
                JOIN kullanici k ON k.kullaniciId = a.adminId
                WHERE arama_metni(k.ad || ' ' || k.soyad) LIKE arama_metni(?) OR arama_metni(k.email) LIKE arama_metni(?)
                ORDER BY a.adminId""", kalip, kalip);
    }

    /** ad, soyad, email, yetki */
    public Object[] yonetici(int id) throws SQLException {
        return Veritabani.satirlar("""
                SELECT k.ad, k.soyad, k.email, a.yetki
                FROM kullanici k JOIN admin a ON a.adminId = k.kullaniciId
                WHERE k.kullaniciId = ?""", id).get(0);
    }

    public void yoneticiEkle(String ad, String soyad, String email, String sifre, String yetki) throws SQLException {
        Veritabani.calistir("CALL yonetici_ekle(?, ?, ?, ?, ?)", ad, soyad, email, sifre, yetki);
    }

    public void yoneticiGuncelle(int id, String ad, String soyad, String email, String yetki) throws SQLException {
        Veritabani.islem(() -> {
            Veritabani.calistir("UPDATE kullanici SET ad = ?, soyad = ?, email = sadelestir(?) WHERE kullaniciId = ?",
                    ad, soyad, email, id);
            Veritabani.calistir("UPDATE admin SET yetki = ? WHERE adminId = ?", yetki, id);
        });
    }

    /** Kursu olan yönetici silinemez (kurs.adminId). Son tam yetkiliyi trigger korur. */
    public void yoneticiSil(int id) throws SQLException {
        Veritabani.calistir("DELETE FROM kullanici WHERE kullaniciId = ?", id);
    }
}
