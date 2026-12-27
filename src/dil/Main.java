package dil;

import dil.ui.GirisEkrani;
import dil.ui.Arayuz;

import javax.swing.*;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Arayuz.temaKur();
            if (baglan()) new GirisEkrani().setVisible(true);
        });
    }

    /** Ayar dosyasını okur, veritabanı şifresini sorar. Vazgeçilirse false döner. */
    private static boolean baglan() {
        Properties ayar = new Properties();
        try (Reader r = new InputStreamReader(
                Files.newInputStream(Path.of("ayarlar.properties")), StandardCharsets.UTF_8)) {
            ayar.load(r);
        } catch (Exception e) {
            Arayuz.hata(null, "ayarlar.properties okunamadı. Program proje klasöründen çalıştırılmalı.");
            return false;
        }
        while (true) {
            JPasswordField sifre = new JPasswordField(18);
            Object[] icerik = {"PostgreSQL şifresi (" + ayar.getProperty("kullanici") + "):", sifre};
            if (JOptionPane.showConfirmDialog(null, icerik, "Veritabanı bağlantısı",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return false;
            try {
                Veritabani.baglan(ayar.getProperty("url"), ayar.getProperty("kullanici"),
                        new String(sifre.getPassword()));
                return true;
            } catch (SQLException e) {
                Arayuz.hata(null, "Bağlanılamadı: " + e.getMessage());
            }
        }
    }
}
