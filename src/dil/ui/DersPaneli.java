package dil.ui;

import dil.Secim;
import dil.dao.DersDao;
import dil.dao.UniteDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

public class DersPaneli extends CrudPaneli {
    private final DersDao dao = new DersDao();

    @Override
    protected DefaultTableModel listele(String aranan) throws SQLException {
        return dao.listele(aranan);
    }

    @Override
    protected boolean form(Integer id) throws SQLException {
        Object[] d = id == null ? new Object[]{1, "", 30, null} : dao.bul(id);
        JSpinner sira = Arayuz.sayi(d[0]);
        JTextField baslik = new JTextField((String) d[1], 24);
        JSpinner puan = Arayuz.sayi(d[2]);
        JComboBox<Secim> unite = Arayuz.liste(new UniteDao().secimler(), d[3]);
        unite.setEnabled(id == null);
        return Arayuz.form(this, id == null ? "Yeni ders" : "Dersi güncelle", () -> {
            if (id == null) dao.ekle(Arayuz.deger(sira), baslik.getText().trim(), Arayuz.deger(puan), Arayuz.secili(unite));
            else dao.guncelle(id, Arayuz.deger(sira), baslik.getText().trim(), Arayuz.deger(puan));
        }, "Ünite", unite, "Sıra", sira, "Başlık", baslik, "Kazanılacak puan", puan);
    }

    @Override
    protected void sil(int id) throws SQLException {
        dao.sil(id);
    }
}
