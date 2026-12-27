package dil.ui;

import dil.Secim;
import dil.dao.AlistirmaDao;
import dil.dao.AlistirmaDao.Secenek;
import dil.dao.DersDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class AlistirmaPaneli extends CrudPaneli {
    static final String COKTAN_SECMELI = "Çoktan seçmeli";
    private final AlistirmaDao dao = new AlistirmaDao();

    @Override
    protected DefaultTableModel listele(String aranan) throws SQLException {
        return dao.listele(aranan);
    }

    @Override
    protected boolean form(Integer id) throws SQLException {
        Object[] a = id == null ? new Object[]{1, "", null, null} : dao.bul(id);
        String mevcut = id == null ? "" : dao.secenekler(id).stream()
                .map(s -> (s.dogru() ? "*" : "") + s.metin()).collect(Collectors.joining("\n"));
        JSpinner sira = Arayuz.sayi(a[0]);
        JTextField soru = new JTextField((String) a[1], 30);
        JComboBox<Secim> ders = Arayuz.liste(new DersDao().secimler(), a[2]);
        JComboBox<Secim> tip = Arayuz.liste(dao.tipler(), a[3]);
        JTextArea secenekler = new JTextArea(mevcut, 5, 30);
        ders.setEnabled(id == null);
        return Arayuz.form(this, id == null ? "Yeni alıştırma" : "Alıştırmayı güncelle", () -> {
            List<Secenek> liste = secenekleriOku(secenekler.getText(), tip.getSelectedItem().toString());
            if (id == null) dao.ekle(Arayuz.deger(sira), soru.getText().trim(), Arayuz.secili(ders), Arayuz.secili(tip), liste);
            else dao.guncelle(id, Arayuz.deger(sira), soru.getText().trim(), Arayuz.secili(tip), liste);
        }, "Ders", ders, "Sıra", sira, "Tip", tip, "Soru", soru,
                "<html>Cevaplar<br>(her satıra bir tane,<br>doğrunun başına *)</html>", new JScrollPane(secenekler));
    }

    /** Her satır bir seçenektir; doğru olanlar * ile başlar. */
    static List<Secenek> secenekleriOku(String metin, String tip) {
        List<Secenek> liste = metin.lines().map(String::trim).filter(s -> !s.isEmpty() && !s.equals("*"))
                .map(s -> s.startsWith("*") ? new Secenek(s.substring(1).trim(), true) : new Secenek(s, false))
                .toList();
        long dogru = liste.stream().filter(Secenek::dogru).count();
        if (dogru == 0) throw new IllegalArgumentException("En az bir doğru cevap olmalı (satırın başına * koyun).");
        if (tip.equals(COKTAN_SECMELI) && (dogru != 1 || liste.size() < 2))
            throw new IllegalArgumentException("Çoktan seçmelide en az 2 seçenek ve tek doğru cevap olmalı.");
        if (!tip.equals(COKTAN_SECMELI) && dogru != liste.size())
            throw new IllegalArgumentException("Bu tipte bütün satırlar kabul edilen cevaptır; hepsi * ile başlamalı.");
        return liste;
    }

    @Override
    protected void sil(int id) throws SQLException {
        dao.sil(id);
    }
}
