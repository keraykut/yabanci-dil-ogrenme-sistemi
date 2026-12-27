package dil.ui;

import dil.dao.KullaniciDao.Oturum;

import javax.swing.*;
import java.awt.*;

public class AdminEkrani extends JFrame {
    public AdminEkrani(Oturum oturum) {
        super("Yabancı Dil Öğrenme Sistemi");
        boolean tamYetki = oturum.tip().equals("ADMIN");
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Kurslar", new KursPaneli(oturum.id()));
        sekmeler.addTab("Üniteler", new UnitePaneli());
        sekmeler.addTab("Dersler", new DersPaneli());
        sekmeler.addTab("Alıştırmalar", new AlistirmaPaneli());
        // İçerik editörü kullanıcı hesaplarını ve raporları görmez
        if (tamYetki) {
            sekmeler.addTab("Öğrenciler", new OgrenciPaneli());
            sekmeler.addTab("Yöneticiler", new YoneticiPaneli(oturum.id()));
            sekmeler.addTab("Raporlar", new RaporPaneli());
        }
        // Her sekme açıldığında veri tazelenir
        sekmeler.addChangeListener(e -> yenile(sekmeler.getSelectedComponent()));
        yenile(sekmeler.getSelectedComponent());

        add(Arayuz.ustSerit(oturum.adSoyad(), tamYetki ? "Yönetici" : "İçerik editörü",
                () -> GirisEkrani.cikis(this)), BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private static void yenile(Component sekme) {
        if (sekme instanceof CrudPaneli p) p.yenile();
        else if (sekme instanceof RaporPaneli p) p.yenile();
    }
}
