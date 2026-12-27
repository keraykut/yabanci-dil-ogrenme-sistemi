package dil;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

/** Tek bağlantı ve ortak sorgu yardımcıları. Değerler her zaman ? ile gönderilir (SQL injection'a karşı). */
public final class Veritabani {
    private static Connection baglanti;

    private Veritabani() {
    }

    public static void baglan(String url, String kullanici, String sifre) throws SQLException {
        baglanti = DriverManager.getConnection(url, kullanici, sifre);
    }

    /** INSERT, UPDATE, DELETE ve CALL için. */
    public static void calistir(String sql, Object... degerler) throws SQLException {
        try (PreparedStatement ps = hazirla(sql, degerler)) {
            ps.execute();
        }
    }

    /** Sorgu sonucunu satır listesi olarak döndürür. */
    public static List<Object[]> satirlar(String sql, Object... degerler) throws SQLException {
        try (PreparedStatement ps = hazirla(sql, degerler); ResultSet rs = ps.executeQuery()) {
            int n = rs.getMetaData().getColumnCount();
            List<Object[]> liste = new ArrayList<>();
            while (rs.next()) {
                Object[] satir = new Object[n];
                for (int i = 0; i < n; i++) satir[i] = rs.getObject(i + 1);
                liste.add(satir);
            }
            return liste;
        }
    }

    /** Sorgu sonucunu JTable'a verilebilecek, düzenlenemez bir modele çevirir. */
    public static DefaultTableModel tablo(String sql, Object... degerler) throws SQLException {
        try (PreparedStatement ps = hazirla(sql, degerler); ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData bilgi = rs.getMetaData();
            Vector<String> basliklar = new Vector<>();
            for (int i = 1; i <= bilgi.getColumnCount(); i++) basliklar.add(bilgi.getColumnLabel(i));
            DefaultTableModel model = new DefaultTableModel(basliklar, 0) {
                @Override
                public boolean isCellEditable(int satir, int sutun) {
                    return false;
                }
            };
            while (rs.next()) {
                Vector<Object> satir = new Vector<>();
                for (int i = 1; i <= bilgi.getColumnCount(); i++) satir.add(rs.getObject(i));
                model.addRow(satir);
            }
            return model;
        }
    }

    /** İlk sütunu id, ikinci sütunu ad olan sorgular için. */
    public static List<Secim> secimler(String sql, Object... degerler) throws SQLException {
        List<Secim> liste = new ArrayList<>();
        for (Object[] s : satirlar(sql, degerler)) liste.add(new Secim((Integer) s[0], (String) s[1]));
        return liste;
    }

    public interface Is {
        void yap() throws SQLException;
    }

    /** Birden çok komutu tek transaction'da çalıştırır; hata olursa hepsini geri alır. */
    public static void islem(Is is) throws SQLException {
        baglanti.setAutoCommit(false);
        try {
            is.yap();
            baglanti.commit();
        } catch (SQLException | RuntimeException e) {
            baglanti.rollback();
            throw e;
        } finally {
            baglanti.setAutoCommit(true);
        }
    }

    private static PreparedStatement hazirla(String sql, Object... degerler) throws SQLException {
        PreparedStatement ps = baglanti.prepareStatement(sql);
        for (int i = 0; i < degerler.length; i++) ps.setObject(i + 1, degerler[i]);
        return ps;
    }
}
