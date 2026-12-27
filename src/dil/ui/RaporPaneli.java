package dil.ui;

import dil.dao.RaporDao;

import javax.swing.*;
import java.awt.*;

public class RaporPaneli extends JPanel {
    private final RaporDao dao = new RaporDao();
    private final JComboBox<String> rapor = new JComboBox<>(dao.adlar());
    private final JTable tablo = Arayuz.tablo();

    public RaporPaneli() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ust.add(new JLabel("Rapor:"));
        ust.add(rapor);
        rapor.addActionListener(e -> yenile());
        add(ust, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
    }

    public void yenile() {
        Arayuz.dene(this, () -> tablo.setModel(dao.calistir((String) rapor.getSelectedItem())));
    }
}
