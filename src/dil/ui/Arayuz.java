package dil.ui;

import dil.Secim;
import dil.Veritabani;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

/** Ekranların ortak parçaları: hata mesajı, form penceresi, açılır liste. */
public final class Arayuz {
    public static final Color ANA_RENK = new Color(31, 78, 121);
    private static final Color ACIK = new Color(221, 232, 243);
    private static final Color SERIT = new Color(245, 248, 251);
    /** Kısa değer taşıyan sütunlar dar tutulur, kalan yer metin sütunlarına gider. */
    private static final Set<String> DAR = Set.of("No", "Sıra", "Puan", "XP", "Ders", "Ünite", "Öğrenci", "Seviye",
            "Rozet", "Seri", "Cevap", "Yanlış", "İlerleme");

    private Arayuz() {
    }

    /** Windows, Mac ve Linux'ta aynı görünüm. Ekranlar açılmadan önce bir kez çağrılır. */
    public static void temaKur() {
        try {
            UIManager.put("control", new Color(250, 251, 253));
            UIManager.put("nimbusBase", ANA_RENK);
            UIManager.put("nimbusBlueGrey", new Color(190, 202, 214));
            UIManager.put("nimbusSelectionBackground", new Color(62, 116, 168));
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Nimbus yoksa Java'nın varsayılan görünümüyle devam edilir
        }
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.cancelButtonText", "Vazgeç");
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
    }

    /** Ekranın üstündeki renkli şerit: uygulama adı, kullanıcı ve çıkış düğmesi. */
    public static JPanel ustSerit(String adSoyad, String rol, Runnable cikis) {
        JLabel ad = new JLabel("Yabancı Dil Öğrenme Sistemi");
        ad.setFont(ad.getFont().deriveFont(Font.BOLD, 17f));
        ad.setForeground(Color.WHITE);
        JLabel kullanici = new JLabel(adSoyad + "  (" + rol + ")");
        kullanici.setForeground(Color.WHITE);
        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        sag.setOpaque(false);
        sag.add(kullanici);
        sag.add(ikincilDugme("Çıkış yap", cikis));
        JPanel serit = new JPanel(new BorderLayout());
        serit.setBackground(ANA_RENK);
        serit.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 4));
        serit.add(ad, BorderLayout.WEST);
        serit.add(sag, BorderLayout.EAST);
        return serit;
    }

    public static void hata(Component ust, String mesaj) {
        JOptionPane.showMessageDialog(ust, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    /** İşi yapar; veritabanı ya da giriş hatasını kullanıcıya gösterir. Başarılıysa true. */
    public static boolean dene(Component ust, Veritabani.Is is) {
        try {
            is.yap();
            return true;
        } catch (SQLException e) {
            hata(ust, aciklama(e));
        } catch (IllegalArgumentException e) {
            hata(ust, e.getMessage());
        }
        return false;
    }

    /** PostgreSQL hata kodunu anlaşılır bir cümleye çevirir. */
    public static String aciklama(SQLException e) {
        String kod = e.getSQLState() == null ? "" : e.getSQLState();
        return switch (kod) {
            case "23505" -> "Bu kayıt zaten var (aynı ad, e-posta ya da sıra numarası kullanılmış).";
            case "23503" -> "Bu kayıt kullanımda: ona bağlı öğrenci kaydı ya da geçmişi olduğu için silinemez.";
            case "23514" -> e.getMessage().contains("kurs_diller_farkli")
                    ? "Kaynak dil ile hedef dil aynı olamaz."
                    : "Girilen değer geçersiz. Boş alan, 0'dan küçük sayı ya da hatalı e-posta olabilir.";
            case "22001" -> "Girilen metin çok uzun.";
            // RAISE EXCEPTION: "ERROR: mesaj\n  Where: ..." biçiminde gelir, yalnızca mesaj gösterilir
            case "P0001" -> e.getMessage().lines().findFirst().orElse("").replaceFirst("^\\p{Lu}+: ", "");
            default -> "Veritabanı hatası: " + e.getMessage();
        };
    }

    /** "etiket, bileşen, etiket, bileşen…" sırasıyla form açar. Kaydetme başarısızsa form açık kalır. */
    public static boolean form(Component ust, String baslik, Veritabani.Is kaydet, Object... alanlar) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < alanlar.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            panel.add(new JLabel((String) alanlar[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            panel.add((Component) alanlar[i + 1], c);
        }
        while (JOptionPane.showConfirmDialog(ust, panel, baslik, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (dene(ust, kaydet)) return true;
        }
        return false;
    }

    public static JComboBox<Secim> liste(List<Secim> secimler, Object seciliId) {
        JComboBox<Secim> kutu = new JComboBox<>(secimler.toArray(new Secim[0]));
        for (Secim s : secimler) if (Integer.valueOf(s.id()).equals(seciliId)) kutu.setSelectedItem(s);
        return kutu;
    }

    public static int secili(JComboBox<Secim> kutu) {
        Secim s = (Secim) kutu.getSelectedItem();
        if (s == null) throw new IllegalArgumentException("Listeden bir seçim yapılmalı.");
        return s.id();
    }

    public static JSpinner sayi(Object deger) {
        return new JSpinner(new SpinnerNumberModel(((Number) deger).intValue(), 1, 10000, 1));
    }

    public static int deger(JSpinner s) {
        return (Integer) s.getValue();
    }

    public static JTable tablo() {
        JTable t = new JTable() {
            @Override
            public void setModel(TableModel model) {
                super.setModel(model);
                for (int i = 0; i < getColumnCount(); i++) {
                    TableColumn s = getColumnModel().getColumn(i);
                    boolean dar = DAR.contains(getColumnName(i)) && !metinSutunu(model, i);
                    s.setPreferredWidth(dar ? 60 : 200);
                }
            }
        };
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili, boolean odak,
                                                           int satir, int sutun) {
                super.getTableCellRendererComponent(tablo, deger, secili, false, satir, sutun);
                if (!secili) setBackground(satir % 2 == 0 ? Color.WHITE : SERIT);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili, boolean odak,
                                                           int satir, int sutun) {
                super.getTableCellRendererComponent(tablo, deger, false, false, satir, sutun);
                setFont(getFont().deriveFont(Font.BOLD));
                setBackground(ACIK);
                setForeground(ANA_RENK);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                return this;
            }
        });
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Seçili satırın ilk sütunundaki id; seçim yoksa null. */
    public static Integer seciliId(JTable t) {
        int satir = t.getSelectedRow();
        return satir < 0 ? null : ((Number) t.getValueAt(satir, 0)).intValue();
    }

    /** "Ders" ve "Öğrenci" gibi adlar bir raporda sayı, diğerinde metin olabilir. */
    private static boolean metinSutunu(TableModel model, int sutun) {
        for (int i = 0; i < model.getRowCount(); i++)
            if (model.getValueAt(i, sutun) instanceof String s && s.length() > 8) return true;
        return false;
    }

    /** Ekranın asıl işi için dolu renkli düğme. */
    public static JButton dugme(String ad, Runnable is) {
        return dugme(ad, is, ANA_RENK, Color.WHITE);
    }

    public static JButton ikincilDugme(String ad, Runnable is) {
        return dugme(ad, is, ACIK, ANA_RENK);
    }

    private static JButton dugme(String ad, Runnable is, Color zemin, Color yazi) {
        JButton b = new JButton(ad);
        b.setUI(new BasicButtonUI());
        b.setBackground(zemin);
        b.setForeground(yazi);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> is.run());
        return b;
    }
}
