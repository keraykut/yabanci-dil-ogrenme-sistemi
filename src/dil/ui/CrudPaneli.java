package dil.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Listele / Ara / Ekle / Güncelle / Sil ekranlarının ortak gövdesi. Alt sınıflar yalnızca farklı olan kısmı yazar. */
public abstract class CrudPaneli extends JPanel {
    protected final JTable tablo = Arayuz.tablo();
    private final JTextField arama = new JTextField(16);

    protected CrudPaneli() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dugmeler.add(Arayuz.dugme("Ekle", () -> formAc(null)));
        dugmeler.add(Arayuz.ikincilDugme("Güncelle", () -> {
            Integer id = seciliId();
            if (id != null) formAc(id);
        }));
        dugmeler.add(Arayuz.ikincilDugme("Sil", this::silmeyiSor));
        dugmeler.add(new JLabel("   Ara:"));
        dugmeler.add(arama);
        dugmeler.add(Arayuz.ikincilDugme("Ara", this::yenile));
        dugmeler.add(Arayuz.ikincilDugme("Temizle", () -> {
            arama.setText("");
            yenile();
        }));
        arama.addActionListener(e -> yenile());   // Enter tuşu
        add(dugmeler, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
    }

    protected abstract DefaultTableModel listele(String aranan) throws SQLException;

    /** id null ise yeni kayıt formu. Kaydedildiyse true döner. */
    protected abstract boolean form(Integer id) throws SQLException;

    protected abstract void sil(int id) throws SQLException;

    public void yenile() {
        Arayuz.dene(this, () -> tablo.setModel(listele(arama.getText().trim())));
    }

    private void formAc(Integer id) {
        Arayuz.dene(this, () -> {
            if (form(id)) yenile();
        });
    }

    private void silmeyiSor() {
        Integer id = seciliId();
        if (id == null) return;
        int cevap = JOptionPane.showConfirmDialog(this, "Seçili kayıt ve ona bağlı içerik silinsin mi?",
                "Sil", JOptionPane.YES_NO_OPTION);
        if (cevap == JOptionPane.YES_OPTION && Arayuz.dene(this, () -> sil(id))) yenile();
    }

    private Integer seciliId() {
        Integer id = Arayuz.seciliId(tablo);
        if (id == null) Arayuz.hata(this, "Önce tablodan bir satır seçin.");
        return id;
    }
}
