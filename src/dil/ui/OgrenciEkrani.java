package dil.ui;

import dil.Secim;
import dil.dao.KullaniciDao.Oturum;
import dil.dao.OgrenmeDao;
import dil.dao.RaporDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class OgrenciEkrani extends JFrame {
    private final OgrenmeDao dao = new OgrenmeDao();
    private final int ogrenciId;
    private final JLabel ozet = new JLabel();
    private final JTable kurslar = Arayuz.tablo();
    private final JTable dersler = Arayuz.tablo();
    private final JTable rozetler = Arayuz.tablo();
    private final JTable siralama = Arayuz.tablo();

    public OgrenciEkrani(Oturum oturum) {
        super("Yabancı Dil Öğrenme Sistemi");
        ogrenciId = oturum.id();

        ozet.setFont(ozet.getFont().deriveFont(Font.BOLD, 15f));
        ozet.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        kurslar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) dersleriGoster();
        });

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Derslerim", dersSekmesi());
        sekmeler.addTab("Rozetler", new JScrollPane(rozetler));
        sekmeler.addTab("Sıralama", new JScrollPane(siralama));

        JPanel ust = new JPanel(new BorderLayout());
        ust.add(Arayuz.ustSerit(oturum.adSoyad(), "Öğrenci", () -> GirisEkrani.cikis(this)), BorderLayout.NORTH);
        ust.add(ozet, BorderLayout.CENTER);
        add(ust, BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
        yenile();
        setSize(860, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel dersSekmesi() {
        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dugmeler.add(Arayuz.dugme("Kursa kaydol", this::kaydol));
        dugmeler.add(Arayuz.dugme("Seçili dersi çöz", this::dersiCoz));
        JSplitPane bol = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(kurslar), new JScrollPane(dersler));
        bol.setDividerLocation(140);
        JPanel p = new JPanel(new BorderLayout());
        p.add(dugmeler, BorderLayout.NORTH);
        p.add(bol, BorderLayout.CENTER);
        return p;
    }

    private void yenile() {
        Integer secili = Arayuz.seciliId(kurslar);
        Arayuz.dene(this, () -> {
            Object[] o = dao.ozet(ogrenciId);
            ozet.setText(o[0] + " XP   |   " + o[1] + " ders   |   Seri: " + o[2] + " gün (en uzun " + o[3] + ")");
            kurslar.setModel(dao.kurslarim(ogrenciId));
            rozetler.setModel(dao.rozetler(ogrenciId));
            siralama.setModel(new RaporDao().calistir("XP sıralaması"));
        });
        // Yenilemeden önceki kurs seçili kalsın, seçim yoksa ilk kurs seçilsin
        int satir = 0;
        for (int i = 0; i < kurslar.getRowCount(); i++)
            if (kurslar.getValueAt(i, 0).equals(secili)) satir = i;
        if (kurslar.getRowCount() > 0) kurslar.setRowSelectionInterval(satir, satir);
        dersleriGoster();
    }

    private void dersleriGoster() {
        Integer kursId = Arayuz.seciliId(kurslar);
        if (kursId == null) dersler.setModel(new DefaultTableModel());
        else Arayuz.dene(this, () -> dersler.setModel(dao.dersler(ogrenciId, kursId)));
    }

    private void kaydol() {
        Arayuz.dene(this, () -> {
            List<Secim> liste = dao.kayitliOlmadigiKurslar(ogrenciId);
            if (liste.isEmpty()) throw new IllegalArgumentException("Bütün kurslara zaten kayıtlısınız.");
            JComboBox<Secim> kurs = Arayuz.liste(liste, null);
            if (Arayuz.form(this, "Kursa kaydol", () -> dao.kursaKaydol(ogrenciId, Arayuz.secili(kurs)), "Kurs", kurs))
                yenile();
        });
    }

    private void dersiCoz() {
        Integer dersId = Arayuz.seciliId(dersler);
        Arayuz.dene(this, () -> {
            if (dersId == null) throw new IllegalArgumentException("Önce alttaki tablodan bir ders seçin.");
            int satir = dersler.getSelectedRow();
            if (!"Bekliyor".equals(dersler.getValueAt(satir, 4)))
                throw new IllegalArgumentException("Bu dersi zaten tamamladınız.");
            var sorular = dao.sorular(dersId);
            if (sorular.isEmpty()) throw new IllegalArgumentException("Bu derste henüz alıştırma yok.");
            new DersPenceresi(this, ogrenciId, dersId, (String) dersler.getValueAt(satir, 2), sorular).setVisible(true);
            yenile();
        });
    }
}
