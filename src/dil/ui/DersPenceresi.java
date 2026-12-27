package dil.ui;

import dil.dao.AlistirmaDao;
import dil.dao.AlistirmaDao.Secenek;
import dil.dao.OgrenmeDao;
import dil.dao.OgrenmeDao.Soru;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/** Bir dersin sorularını sırayla sorar, sonunda ders_tamamla prosedürünü çağırır. */
public class DersPenceresi extends JDialog {
    private final OgrenmeDao dao = new OgrenmeDao();
    private final int ogrenciId;
    private final int dersId;
    private final List<Soru> sorular;
    private int sira = 0;
    private boolean cevaplandi;

    private final JLabel soru = new JLabel();
    private final JPanel cevapAlani = new JPanel();
    private final JLabel sonuc = new JLabel(" ");
    private final JButton ileri = Arayuz.dugme("", () -> { });
    private final JTextField metin = new JTextField(24);
    private ButtonGroup grup;
    private List<Secenek> secenekler;

    public DersPenceresi(Frame ust, int ogrenciId, int dersId, String baslik, List<Soru> sorular) throws SQLException {
        super(ust, baslik, true);
        this.ogrenciId = ogrenciId;
        this.dersId = dersId;
        this.sorular = sorular;

        soru.setFont(soru.getFont().deriveFont(Font.BOLD, 16f));
        cevapAlani.setLayout(new BoxLayout(cevapAlani, BoxLayout.Y_AXIS));
        ileri.addActionListener(e -> Arayuz.dene(this, this::ilerle));
        getRootPane().setDefaultButton(ileri);

        JPanel alt = new JPanel(new BorderLayout());
        alt.add(sonuc, BorderLayout.CENTER);
        alt.add(ileri, BorderLayout.EAST);
        JPanel p = new JPanel(new BorderLayout(10, 14));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(soru, BorderLayout.NORTH);
        p.add(cevapAlani, BorderLayout.CENTER);
        p.add(alt, BorderLayout.SOUTH);
        setContentPane(p);
        soruyuGoster();
        setSize(560, 300);
        setLocationRelativeTo(ust);
    }

    private void soruyuGoster() throws SQLException {
        Soru s = sorular.get(sira);
        cevaplandi = false;
        secenekler = new AlistirmaDao().secenekler(s.id());
        soru.setText((sira + 1) + "/" + sorular.size() + "  " + s.metin());
        sonuc.setText(" ");
        ileri.setText("Cevapla");
        cevapAlani.removeAll();
        if (s.tip().equals(AlistirmaPaneli.COKTAN_SECMELI)) {
            grup = new ButtonGroup();
            for (Secenek sec : secenekler) {
                JRadioButton r = new JRadioButton(sec.metin());
                r.setActionCommand(sec.metin());
                grup.add(r);
                cevapAlani.add(r);
            }
        } else {
            grup = null;
            metin.setText("");
            metin.setEditable(true);
            metin.setMaximumSize(new Dimension(Integer.MAX_VALUE, metin.getPreferredSize().height));
            cevapAlani.add(metin);
        }
        cevapAlani.revalidate();
        cevapAlani.repaint();
    }

    private void ilerle() throws SQLException {
        if (!cevaplandi) {
            cevapla();
        } else if (++sira < sorular.size()) {
            soruyuGoster();
        } else {
            int xp = dao.dersiTamamla(ogrenciId, dersId);
            JOptionPane.showMessageDialog(this, "Ders tamamlandı! Kazanılan: " + xp + " XP");
            dispose();
        }
    }

    private void cevapla() throws SQLException {
        String cevap = grup == null ? metin.getText().trim()
                : grup.getSelection() == null ? "" : grup.getSelection().getActionCommand();
        if (cevap.isEmpty()) throw new IllegalArgumentException("Önce bir cevap verin.");
        boolean dogru = dao.cevapla(ogrenciId, sorular.get(sira).id(), cevap);
        String dogrular = secenekler.stream().filter(Secenek::dogru).map(Secenek::metin)
                .collect(Collectors.joining(" / "));
        sonuc.setText(dogru ? "Doğru!" : "Yanlış. Doğru cevap: " + dogrular);
        sonuc.setForeground(dogru ? new Color(0, 130, 60) : new Color(190, 30, 30));
        cevaplandi = true;
        metin.setEditable(false);
        for (Component c : cevapAlani.getComponents()) if (c instanceof JRadioButton) c.setEnabled(false);
        ileri.setText(sira + 1 < sorular.size() ? "Sonraki" : "Dersi bitir");
    }
}
