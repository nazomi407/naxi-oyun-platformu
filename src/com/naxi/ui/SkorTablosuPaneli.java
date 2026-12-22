package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.model.Oyun;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SkorTablosuPaneli extends JPanel {
    private JPanel listePanel;
    private JComboBox<String> oyunSecici;

    public SkorTablosuPaneli() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        ust.setBackground(Tema.ARKA_PLAN);
        ust.add(Tema.etiket("🏆 En Yüksek Skorlar", 22, true, Tema.TURKUAZ));

        List<Oyun> oyunlar = OyunDAO.oyunlariAra("", "Tümü");
        oyunSecici = new JComboBox<>();
        for (Oyun o : oyunlar) oyunSecici.addItem(o.getAd());
        oyunSecici.setPreferredSize(new Dimension(210, 32));
        oyunSecici.addActionListener(e -> skorlariYukle());

        JButton yenileBtn = Tema.koyuButon("Yenile");
        yenileBtn.addActionListener(e -> skorlariYukle());

        ust.add(Box.createHorizontalStrut(15));
        ust.add(oyunSecici);
        ust.add(yenileBtn);

        listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setBackground(Tema.ARKA_PLAN);

        add(ust, BorderLayout.NORTH);
        add(new JScrollPane(listePanel), BorderLayout.CENTER);

        skorlariYukle();
    }

    private void skorlariYukle() {
        listePanel.removeAll();
        String secilen = (String) oyunSecici.getSelectedItem();
        if (secilen != null) {
            List<String> skorlar = OyunDAO.enYuksekSkorlariGetir(secilen);
            if (skorlar.isEmpty()) {
                listePanel.add(Tema.etiket("Bu oyun için henüz skor kaydedilmemiş. İlk rekoru sen kır!", 14, false, Tema.YAZI_GRI));
            } else {
                for (String s : skorlar) {
                    JPanel satir = new JPanel(new BorderLayout());
                    satir.setBackground(Tema.KART_ARKA_PLAN);
                    satir.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
                        new EmptyBorder(12, 16, 12, 16)
                    ));
                    satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
                    satir.add(Tema.etiket(s, 15, true, Tema.YAZI_BEYAZ), BorderLayout.WEST);
                    listePanel.add(satir);
                    listePanel.add(Box.createVerticalStrut(8));
                }
            }
        }
        listePanel.revalidate();
        listePanel.repaint();
    }
}
