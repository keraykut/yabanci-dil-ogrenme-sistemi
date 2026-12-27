package dil;

import dil.dao.*;
import dil.dao.AlistirmaDao.Secenek;
import dil.dao.KullaniciDao.Oturum;
import dil.ui.Arayuz;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

/**
 * Arayüzün kullandığı bütün işlemleri gerçek veritabanında dener.
 * 01-05 dosyaları yeni çalıştırılmış ayrı bir deneme veritabanında çalıştırılır; veriyi değiştirir.
 * Kullanım: java -cp "test-out:lib/*" dil.Testler <url> <kullanici> <sifre>
 */
public class Testler {
    private static int gecen, kalan;

    private static void bekle(String ad, boolean sonuc) {
        if (sonuc) gecen++; else kalan++;
        System.out.println((sonuc ? "GEÇTİ  " : "KALDI  ") + ad);
    }

    /** İşlemin hata vermesi ve kullanıcıya gösterilen mesajın beklenen metni içermesi gerekir. */
    private static void hataBekle(String ad, String mesaj, Veritabani.Is is) {
        try {
            is.yap();
            bekle(ad + " (hata bekleniyordu)", false);
        } catch (SQLException e) {
            bekle(ad, Arayuz.aciklama(e).contains(mesaj));
        }
    }

    private static int son(DefaultTableModel t) {
        int id = 0;
        for (int i = 0; i < t.getRowCount(); i++) id = Math.max(id, ((Number) t.getValueAt(i, 0)).intValue());
        return id;
    }

    private static boolean var(DefaultTableModel t, String deger) {
        for (int i = 0; i < t.getRowCount(); i++)
            for (int j = 0; j < t.getColumnCount(); j++) if (deger.equals(String.valueOf(t.getValueAt(i, j)))) return true;
        return false;
    }

    public static void main(String[] a) throws SQLException {
        Veritabani.baglan(a[0], a[1], a.length > 2 ? a[2] : "");
        KullaniciDao kullanici = new KullaniciDao();
        KursDao kurs = new KursDao();
        UniteDao unite = new UniteDao();
        DersDao ders = new DersDao();
        AlistirmaDao alistirma = new AlistirmaDao();
        OgrenmeDao ogrenme = new OgrenmeDao();

        // Giriş ve kullanıcı tipleri
        Oturum admin = kullanici.giris("admin@dil.com", "admin123");
        bekle("Yönetici girişi", admin != null && admin.tip().equals("ADMIN"));
        bekle("Editör girişi", "EDITOR".equals(kullanici.giris("editor@dil.com", "editor123").tip()));
        bekle("Öğrenci girişi", "OGRENCI".equals(kullanici.giris("ayse@dil.com", "ogrenci123").tip()));
        bekle("E-postada büyük harf ve boşluk önemsiz", kullanici.giris(" Ayse@Dil.com ", "ogrenci123") != null);
        bekle("Yanlış şifre reddedilir", kullanici.giris("admin@dil.com", "yanlis") == null);
        bekle("SQL injection denemesi reddedilir", kullanici.giris("admin@dil.com", "' OR '1'='1") == null);

        // Kurs
        kurs.ekle("Deneme Kursu", 1, 4, admin.id());
        int kursId = son(kurs.listele("deneme"));
        bekle("Kurs ekleme", var(kurs.listele(""), "Deneme Kursu"));
        kurs.guncelle(kursId, "Türkler için İspanyolca", 1, 4);
        bekle("Kurs güncelleme", var(kurs.listele(""), "Türkler için İspanyolca"));
        bekle("Kurs arama, Türkçe harf (ispanyolca > İspanyolca)", kurs.listele("ispanyolca").getRowCount() == 1);
        bekle("Kurs arama, büyük harf (İNGİLİZCE)", var(kurs.listele("İNGİLİZCE"), "Türkler için İngilizce"));
        bekle("Kurs arama, sonuç yok", kurs.listele("qqq").getRowCount() == 0);
        hataBekle("Aynı adla ikinci kurs", "zaten var", () -> kurs.ekle("Türkler için İngilizce", 1, 2, admin.id()));
        hataBekle("Kaynak ve hedef dil aynı", "aynı olamaz", () -> kurs.ekle("X", 1, 1, admin.id()));
        hataBekle("Boş kurs adı", "geçersiz", () -> kurs.ekle(" ", 1, 2, admin.id()));
        hataBekle("Öğrencisi olan kurs silinemez", "silinemez", () -> kurs.sil(1));

        // Ünite
        unite.ekle(1, "Deneme ünitesi", kursId, 1);
        int uniteId = son(unite.listele("deneme"));
        bekle("Ünite ekleme ve arama", unite.listele("deneme").getRowCount() == 1);
        unite.guncelle(uniteId, 2, "Saludos", 2);
        bekle("Ünite güncelleme", "Saludos".equals(unite.bul(uniteId)[1]) && unite.bul(uniteId)[0].equals(2));
        hataBekle("Aynı sıra numarası", "zaten var", () -> unite.ekle(2, "Y", kursId, 1));

        // Ders
        ders.ekle(1, "Deneme dersi", 20, uniteId);
        int dersId = son(ders.listele("deneme"));
        bekle("Ders ekleme ve arama", ders.listele("deneme").getRowCount() == 1);
        ders.guncelle(dersId, 1, "Hola", 40);
        bekle("Ders güncelleme", "Hola".equals(ders.bul(dersId)[1]) && ders.bul(dersId)[2].equals(40));

        // Alıştırma
        alistirma.ekle(1, "Merhaba?", dersId, 1, List.of(new Secenek("Hola", true), new Secenek("Adios", false)));
        alistirma.ekle(2, "Silinecek soru", dersId, 2, List.of(new Secenek("x", true)));
        int soruId = son(alistirma.listele("Merhaba?"));
        int silinecek = son(alistirma.listele("silinecek"));
        bekle("Alıştırma ekleme", alistirma.secenekler(soruId).size() == 2);
        alistirma.guncelle(soruId, 1, "Merhaba ne demek?", 1,
                List.of(new Secenek("Hola", true), new Secenek("Gracias", false), new Secenek("Adios", false)));
        bekle("Alıştırma ve seçenek güncelleme", alistirma.secenekler(soruId).size() == 3);
        int once = alistirma.listele("").getRowCount();
        hataBekle("Aynı seçenek iki kez", "zaten var", () -> alistirma.ekle(9, "Yarım", dersId, 1,
                List.of(new Secenek("A", true), new Secenek("A", false))));
        bekle("Hatalı seçenekte alıştırma da geri alınır", alistirma.listele("").getRowCount() == once);
        alistirma.sil(silinecek);
        bekle("Alıştırma silme", alistirma.listele("silinecek").getRowCount() == 0);

        // Öğrenci hesabı (stored procedure)
        kullanici.ogrenciEkle("Işıl", "İnce", "ISIL@dil.com", "sifre123", 1);
        int ogrenciId = son(kullanici.ogrenciler("ışıl"));
        bekle("Öğrenci ekleme", "isil@dil.com".equals(kullanici.ogrenci(ogrenciId)[2]));
        bekle("Öğrenci arama, Türkçe harf (isil ince)", kullanici.ogrenciler("isil ince").getRowCount() == 1);
        bekle("Şifre açık metin saklanmaz", ((String) Veritabani.satirlar(
                "SELECT sifre FROM kullanici WHERE kullaniciId = ?", ogrenciId).get(0)[0]).startsWith("$2a$"));
        kullanici.ogrenciGuncelle(ogrenciId, "Işıl", "Kaya", "isil@dil.com", 3);
        bekle("Öğrenci güncelleme", "Kaya".equals(kullanici.ogrenci(ogrenciId)[1]));
        hataBekle("Kısa şifre", "en az 6", () -> kullanici.ogrenciEkle("A", "B", "ab@dil.com", "123", 1));
        hataBekle("Kayıtlı e-posta", "zaten var", () -> kullanici.ogrenciEkle("A", "B", "ayse@dil.com", "123456", 1));
        hataBekle("Hatalı e-posta", "geçersiz", () -> kullanici.ogrenciEkle("A", "B", "eposta", "123456", 1));

        // Ders çözme (trigger ve ders_tamamla)
        hataBekle("Kayıtsız öğrenci cevaplayamaz", "kayıtlı değil", () -> ogrenme.cevapla(ogrenciId, soruId, "Hola"));
        ogrenme.kursaKaydol(ogrenciId, kursId);
        bekle("Kursa kayıt", ogrenme.kurslarim(ogrenciId).getRowCount() == 1);
        hataBekle("Cevaplanmadan ders bitmez", "bütün alıştırmaları", () -> ogrenme.dersiTamamla(ogrenciId, dersId));
        bekle("Yanlış cevap", !ogrenme.cevapla(ogrenciId, soruId, "Adios"));
        bekle("Doğru cevap, harf ve boşluk önemsiz", ogrenme.cevapla(ogrenciId, soruId, " hola "));
        bekle("Son cevap sayılır, tam puan", ogrenme.dersiTamamla(ogrenciId, dersId) == 40);
        Object[] ozet = ogrenme.ozet(ogrenciId);
        bekle("Trigger toplam XP'yi artırır", ((Number) ozet[0]).intValue() == 40);
        bekle("Trigger seriyi başlatır", ((Number) ozet[2]).intValue() == 1);
        bekle("Trigger rozet verir", ((Number) Veritabani.satirlar(
                "SELECT count(*) FROM ogrenciRozet WHERE ogrenciId = ?", ogrenciId).get(0)[0]).intValue() == 1);
        hataBekle("Ders ikinci kez tamamlanamaz", "zaten tamamlanmış", () -> ogrenme.dersiTamamla(ogrenciId, dersId));
        hataBekle("Çözülmüş ders silinemez", "silinemez", () -> ders.sil(dersId));

        // Raporlar
        RaporDao rapor = new RaporDao();
        for (String ad : rapor.adlar()) bekle("Rapor: " + ad, rapor.calistir(ad).getColumnCount() > 0);

        // Silme
        kullanici.ogrenciSil(ogrenciId);
        bekle("Öğrenci geçmişiyle silinir", kullanici.ogrenciler("isil").getRowCount() == 0);
        ders.sil(dersId);
        bekle("Ders silme, alıştırmaları da gider", alistirma.listele("Merhaba ne demek").getRowCount() == 0);
        unite.sil(uniteId);
        bekle("Ünite silme", unite.listele("saludos").getRowCount() == 0);
        kurs.sil(kursId);
        bekle("Kurs silme", kurs.listele("ispanyolca").getRowCount() == 0);

        // Yönetici hesapları ve yetki
        kullanici.yoneticiEkle("Can", "Ak", "can@dil.com", "sifre123", "icerik");
        int canId = son(kullanici.yoneticiler("can"));
        bekle("Yönetici ekleme ve arama", kullanici.yoneticiler("can").getRowCount() == 1);
        hataBekle("Son tam yetkilinin yetkisi düşürülemez", "Son tam yetkili",
                () -> kullanici.yoneticiGuncelle(admin.id(), "Sistem", "Yöneticisi", "admin@dil.com", "icerik"));
        kullanici.yoneticiGuncelle(canId, "Can", "Ak", "can@dil.com", "tam");
        bekle("Yetki yükseltme", "ADMIN".equals(kullanici.giris("can@dil.com", "sifre123").tip()));
        hataBekle("Kursu olan yönetici silinemez", "silinemez", () -> kullanici.yoneticiSil(admin.id()));
        kullanici.yoneticiSil(canId);
        bekle("Yönetici silme", kullanici.yoneticiler("can").getRowCount() == 0);
        hataBekle("Geçersiz yetki", "geçersiz", () -> kullanici.yoneticiEkle("A", "B", "c@dil.com", "123456", "baska"));

        System.out.println("\n" + gecen + " geçti, " + kalan + " kaldı");
        if (kalan > 0) System.exit(1);
    }
}
