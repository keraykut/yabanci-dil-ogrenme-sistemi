package dil.ui;

import dil.Secim;
import dil.dao.KullaniciDao;
import dil.dao.KursDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

public class KursPaneli extends CrudPaneli {
    private final KursDao dao = new KursDao();
    private final int adminId;

    public KursPaneli(int adminId) {
        this.adminId = adminId;
    }

    @Override
    protected DefaultTableModel listele(String aranan) throws SQLException {
        return dao.listele(aranan);
    }

    @Override
    protected boolean form(Integer id) throws SQLException {
        Object[] k = id == null ? new Object[]{"", null, null} : dao.bul(id);
        JTextField ad = new JTextField((String) k[0], 24);
        JComboBox<Secim> kaynak = Arayuz.liste(new KullaniciDao().diller(), k[1]);
        JComboBox<Secim> hedef = Arayuz.liste(new KullaniciDao().diller(), k[2]);
        return Arayuz.form(this, id == null ? "Yeni kurs" : "Kursu güncelle", () -> {
            if (id == null) dao.ekle(ad.getText().trim(), Arayuz.secili(kaynak), Arayuz.secili(hedef), adminId);
            else dao.guncelle(id, ad.getText().trim(), Arayuz.secili(kaynak), Arayuz.secili(hedef));
        }, "Kurs adı", ad, "Kaynak dil", kaynak, "Hedef dil", hedef);
    }

    @Override
    protected void sil(int id) throws SQLException {
        dao.sil(id);
    }
}
