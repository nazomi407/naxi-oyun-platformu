package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.games.CymaxOyunu;
import com.naxi.games.KafeOyunu;
import com.naxi.model.Oyun;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class OyunlarimPaneli extends JPanel {
    public OyunlarimPaneli(AnaPencere anaPencere) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(Tema.etiket("Oyunlarım (Kütüphane)", 22, true, Tema.TURKUAZ), BorderLayout.NORTH);

        JPanel listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setBackground(Tema.ARKA_PLAN);

        List<Oyun> oyunlar = OyunDAO.kutuphaneGetir(anaPencere.getAktifKullanici().getId());
        if (oyunlar.isEmpty()) {
            listePanel.add(Tema.etiket("Henüz kütüphanende oyun yok. Mağazaya göz atabilirsin!", 14, false, Tema.YAZI_GRI));
        } else {
            for (Oyun o : oyunlar) {
                JPanel satir = new JPanel(new BorderLayout());
                satir.setBackground(Tema.KART_ARKA_PLAN);
                satir.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
                    new EmptyBorder(12, 15, 12, 15)
                ));
                satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

                String hediyeNotu = (o.getHediyeEden() != null) ? "  🎁 [Hediye: " + o.getHediyeEden() + "]" : "";
                satir.add(Tema.etiket(o.getAd() + " (" + o.getKategori() + ")" + hediyeNotu, 15, true, Tema.YAZI_BEYAZ), BorderLayout.WEST);

                JPanel sagButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                sagButonlar.setBackground(Tema.KART_ARKA_PLAN);

                JButton iadeBtn = Tema.koyuButon(o.isOynandiMi() ? "Oynandı (İade Yok)" : "🔄 İade Et");
                iadeBtn.setEnabled(!o.isOynandiMi());
                iadeBtn.addActionListener(e -> {
                    int secim = JOptionPane.showConfirmDialog(this,
                        String.format("%s oyununu iade edip %.2f TL Naxi Para almak istiyor musun?", o.getAd(), o.getFiyat()),
                        "Oyun İadesi", JOptionPane.YES_NO_OPTION);
                    if (secim == JOptionPane.YES_OPTION && OyunDAO.oyunIadeEt(anaPencere.getAktifKullanici(), o)) {
                        anaPencere.bakiyeYenile();
                        JOptionPane.showMessageDialog(this, "Oyun iade edildi! Naxi Paran hesabına yatırıldı.");
                        anaPencere.sayfaGoster(new OyunlarimPaneli(anaPencere));
                    }
                });

                JButton oynaBtn = Tema.turkuazButon("▶ Oyna");
                oynaBtn.addActionListener(e -> {
                    OyunDAO.oyunOynandiIsaretle(anaPencere.getAktifKullanici().getId(), o.getId());
                    iadeBtn.setText("Oynandı (İade Yok)");
                    iadeBtn.setEnabled(false);
                    if (o.getId() == 1 || o.getAd().toLowerCase().contains("cymax")) {
                        new CymaxOyunu(o.getAd(), anaPencere.getAktifKullanici().getId()).setVisible(true);
                    } else if (o.getAd().toLowerCase().contains("kafe")) {
                        new KafeOyunu(o.getAd(), anaPencere.getAktifKullanici().getId()).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, o.getAd() + " için özel 2D oyun sahnesi yakında eklenecek!\nŞu an Cymax 2077 ve Kafe İşletmecisi tam oynanabilir durumda.");
                    }
                });
                sagButonlar.add(iadeBtn);
                sagButonlar.add(oynaBtn);
                satir.add(sagButonlar, BorderLayout.EAST);

                listePanel.add(satir);
                listePanel.add(Box.createVerticalStrut(10));
            }
        }
        JScrollPane kaydirma = new JScrollPane(listePanel);
        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar().setUnitIncrement(22);
        add(kaydirma, BorderLayout.CENTER);
    }
}
