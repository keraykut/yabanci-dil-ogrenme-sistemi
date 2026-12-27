package dil.ui;

import dil.dao.KullaniciDao;
import dil.dao.KullaniciDao.Oturum;

import javax.swing.*;
import java.awt.*;

public class GirisEkrani extends JFrame {
    private final KullaniciDao dao = new KullaniciDao();
    private final JTextField email = new JTextField(20);
    private final JPasswordField sifre = new JPasswordField(20);

    public GirisEkrani() {
        super("Yabancı Dil Öğrenme Sistemi");
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel baslik = new JLabel("Yabancı Dil Öğrenme Sistemi", SwingConstants.CENTER);
        baslik.setFont(baslik.getFont().deriveFont(Font.BOLD, 20f));
        baslik.setForeground(Arayuz.ANA_RENK);
        JButton giris = Arayuz.dugme("Giriş yap", this::girisYap);
        form.add(baslik);
        form.add(new JLabel("E-posta"));
        form.add(email);
        form.add(new JLabel("Şifre"));
        form.add(sifre);
        form.add(giris);
        form.add(Arayuz.ikincilDugme("Öğrenci olarak kayıt ol", this::kayitOl));
        getRootPane().setDefaultButton(giris);
        add(form);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void girisYap() {
        Arayuz.dene(this, () -> {
            Oturum o = dao.giris(email.getText(), new String(sifre.getPassword()));
            if (o == null) throw new IllegalArgumentException("E-posta ya da şifre hatalı.");
            JFrame ekran = o.tip().equals("OGRENCI") ? new OgrenciEkrani(o) : new AdminEkrani(o);
            ekran.setVisible(true);
            dispose();
        });
    }

    private void kayitOl() {
        Arayuz.dene(this, () -> {
            if (OgrenciPaneli.kayitFormu(this))
                JOptionPane.showMessageDialog(this, "Kayıt tamam. Şimdi giriş yapabilirsiniz.");
        });
    }

    static void cikis(JFrame ekran) {
        ekran.dispose();
        new GirisEkrani().setVisible(true);
    }
}
