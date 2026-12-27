package dil.ui;

import dil.Secim;
import dil.dao.KursDao;
import dil.dao.UniteDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

public class UnitePaneli extends CrudPaneli {
    private final UniteDao dao = new UniteDao();

    @Override
    protected DefaultTableModel listele(String aranan) throws SQLException {
        return dao.listele(aranan);
    }

    @Override
    protected boolean form(Integer id) throws SQLException {
        Object[] u = id == null ? new Object[]{1, "", null, null} : dao.bul(id);
        JSpinner sira = Arayuz.sayi(u[0]);
        JTextField baslik = new JTextField((String) u[1], 24);
        JComboBox<Secim> kurs = Arayuz.liste(new KursDao().secimler(), u[2]);
        JComboBox<Secim> seviye = Arayuz.liste(dao.seviyeler(), u[3]);
        // Öğrenci XP'si kursa yazıldığı için var olan içerik başka kursa taşınamaz
        kurs.setEnabled(id == null);
        return Arayuz.form(this, id == null ? "Yeni ünite" : "Üniteyi güncelle", () -> {
            if (id == null) dao.ekle(Arayuz.deger(sira), baslik.getText().trim(), Arayuz.secili(kurs), Arayuz.secili(seviye));
            else dao.guncelle(id, Arayuz.deger(sira), baslik.getText().trim(), Arayuz.secili(seviye));
        }, "Kurs", kurs, "Sıra", sira, "Başlık", baslik, "Seviye", seviye);
    }

    @Override
    protected void sil(int id) throws SQLException {
        dao.sil(id);
    }
}
