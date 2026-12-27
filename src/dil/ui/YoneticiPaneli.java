package dil.ui;

import dil.dao.KullaniciDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

/** Yönetici ve içerik editörü hesapları. Yalnızca tam yetkili yönetici görür. */
public class YoneticiPaneli extends CrudPaneli {
    private static final String[] YETKILER = {"icerik", "tam"};
    private final KullaniciDao dao = new KullaniciDao();
    private final int oturumId;

    public YoneticiPaneli(int oturumId) {
        this.oturumId = oturumId;
    }

    @Override
    protected DefaultTableModel listele(String aranan) throws SQLException {
        return dao.yoneticiler(aranan);
    }

    @Override
    protected boolean form(Integer id) throws SQLException {
        Object[] y = id == null ? new Object[]{"", "", "", "icerik"} : dao.yonetici(id);
        JTextField ad = new JTextField((String) y[0], 20), soyad = new JTextField((String) y[1], 20);
        JTextField email = new JTextField((String) y[2], 20);
        JPasswordField sifre = new JPasswordField(20);
        JComboBox<String> yetki = new JComboBox<>(new String[]{"İçerik editörü", "Tam yetki"});
        yetki.setSelectedIndex("tam".equals(y[3]) ? 1 : 0);
        if (id == null) return Arayuz.form(this, "Yeni yönetici", () -> dao.yoneticiEkle(ad.getText(), soyad.getText(),
                        email.getText(), new String(sifre.getPassword()), YETKILER[yetki.getSelectedIndex()]),
                "Ad", ad, "Soyad", soyad, "E-posta", email, "Şifre (en az 6)", sifre, "Yetki", yetki);
        return Arayuz.form(this, "Yöneticiyi güncelle", () -> dao.yoneticiGuncelle(id, ad.getText().trim(),
                        soyad.getText().trim(), email.getText(), YETKILER[yetki.getSelectedIndex()]),
                "Ad", ad, "Soyad", soyad, "E-posta", email, "Yetki", yetki);
    }

    @Override
    protected void sil(int id) throws SQLException {
        if (id == oturumId) throw new IllegalArgumentException("Kendi hesabınızı silemezsiniz.");
        dao.yoneticiSil(id);
    }
}
