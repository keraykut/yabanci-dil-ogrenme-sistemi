package dil.ui;

import dil.Secim;
import dil.dao.KullaniciDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class OgrenciPaneli extends CrudPaneli {
    private static final KullaniciDao DAO = new KullaniciDao();

    @Override
    protected DefaultTableModel listele(String aranan) throws SQLException {
        return DAO.ogrenciler(aranan);
    }

    @Override
    protected boolean form(Integer id) throws SQLException {
        return id == null ? kayitFormu(this) : guncellemeFormu(id);
    }

    /** Giriş ekranındaki "Kayıt ol" da bu formu kullanır. */
    static boolean kayitFormu(Component ust) throws SQLException {
        JTextField ad = new JTextField(20), soyad = new JTextField(20), email = new JTextField(20);
        JPasswordField sifre = new JPasswordField(20);
        JComboBox<Secim> dil = Arayuz.liste(DAO.diller(), null);
        return Arayuz.form(ust, "Yeni öğrenci", () -> DAO.ogrenciEkle(ad.getText(), soyad.getText(), email.getText(),
                        new String(sifre.getPassword()), Arayuz.secili(dil)),
                "Ad", ad, "Soyad", soyad, "E-posta", email, "Şifre (en az 6)", sifre, "Ana dil", dil);
    }

    private boolean guncellemeFormu(int id) throws SQLException {
        Object[] o = DAO.ogrenci(id);
        JTextField ad = new JTextField((String) o[0], 20), soyad = new JTextField((String) o[1], 20);
        JTextField email = new JTextField((String) o[2], 20);
        JComboBox<Secim> dil = Arayuz.liste(DAO.diller(), o[3]);
        return Arayuz.form(this, "Öğrenciyi güncelle", () -> DAO.ogrenciGuncelle(id, ad.getText().trim(),
                        soyad.getText().trim(), email.getText(), Arayuz.secili(dil)),
                "Ad", ad, "Soyad", soyad, "E-posta", email, "Ana dil", dil);
    }

    @Override
    protected void sil(int id) throws SQLException {
        DAO.ogrenciSil(id);
    }
}
