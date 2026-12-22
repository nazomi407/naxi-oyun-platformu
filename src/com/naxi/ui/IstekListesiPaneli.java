package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.model.Oyun;
import com.naxi.model.SepetOgesi;
import com.naxi.service.KampanyaServisi;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class IstekListesiPaneli extends JPanel {
    public IstekListesiPaneli(AnaPencere anaPencere) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(Tema.etiket("İstek Listesi", 22, true, Tema.TURKUAZ), BorderLayout.NORTH);

        JPanel listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setBackground(Tema.ARKA_PLAN);

        List<Oyun> oyunlar = OyunDAO.istekListesiGetir(anaPencere.getAktifKullanici().getId());
        if (oyunlar.isEmpty()) {
            listePanel.add(Tema.etiket("İstek listen boş.", 14, false, Tema.YAZI_GRI));
        } else {
            for (Oyun o : oyunlar) {
                JPanel satir = new JPanel(new BorderLayout());
                satir.setBackground(Tema.KART_ARKA_PLAN);
                satir.setBorder(new EmptyBorder(12, 15, 12, 15));
                satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

                double fiyat = KampanyaServisi.indirimliFiyatGetir(o);
                satir.add(Tema.etiket(String.format("%s - %.2f TL", o.getAd(), fiyat), 15, true, Tema.YAZI_BEYAZ), BorderLayout.WEST);

                JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                butonlar.setBackground(Tema.KART_ARKA_PLAN);
                JButton sepetBtn = Tema.turkuazButon("Sepete Ekle");
                JButton silBtn = Tema.koyuButon("Cikar");

                sepetBtn.addActionListener(e -> anaPencere.sepeteEkle(new SepetOgesi(o, null)));
                silBtn.addActionListener(e -> {
                    OyunDAO.istekListesindenCikar(anaPencere.getAktifKullanici().getId(), o.getId());
                    anaPencere.sayfaGoster(new IstekListesiPaneli(anaPencere));
                });

                butonlar.add(sepetBtn);
                butonlar.add(silBtn);
                satir.add(butonlar, BorderLayout.EAST);

                listePanel.add(satir);
                listePanel.add(Box.createVerticalStrut(10));
            }
        }
        add(new JScrollPane(listePanel), BorderLayout.CENTER);
    }
}