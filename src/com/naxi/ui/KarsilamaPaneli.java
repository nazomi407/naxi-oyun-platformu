package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.model.Oyun;
import com.naxi.service.KampanyaServisi;
import java.awt.*;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class KarsilamaPaneli extends JPanel {
    private int[] karX = new int[35];
    private int[] karY = new int[35];

    public KarsilamaPaneli(AnaPencere anaPencere) {
        setLayout(new BorderLayout(15, 18));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        Random rnd = new Random();
        for (int i = 0; i < karX.length; i++) {
            karX[i] = rnd.nextInt(900);
            karY[i] = rnd.nextInt(650);
        }

        Timer timer = new Timer(60, e -> {
            for (int i = 0; i < karY.length; i++) {
                karY[i] += 2;
                if (karY[i] > getHeight()) karY[i] = 0;
            }
            repaint();
        });
        timer.start();

    
        JPanel kart = new JPanel();
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBackground(new Color(255, 255, 255, 235));
        kart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 2),
            new EmptyBorder(22, 30, 22, 30)
        ));

        JLabel baslik = Tema.etiket("❄ NAXI KIŞ VİTRİNİ ❄", 28, true, Tema.TURKUAZ);
        baslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        String durum = KampanyaServisi.kisIndirimiAktifMi()
            ? "Kış İndirimleri Başladı! (28 Aralık - 7 Ocak: Tüm Oyunlarda %25 İndirim)"
            : KampanyaServisi.aylikIndirimGunuMu()
            ? "Bugün Ayın Fırsat Günü! Seçili Oyunlarda %30 İndirim!"
            : "Yaklaşan İndirimler: 28 Aralık - 7 Ocak (%25 Kış) | Her Ayın 12 & 24'ü (%30)";

        JLabel alt = Tema.etiket(durum, 14, true, Tema.TURKUAZ_ACIK);
        alt.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel bilgi = Tema.etiket("Kupon Kodları: NAXI10 (%10) | HOSGELDIN (%15) | KIS20 (%20)  •  Her 100 TL'ye 10 TL Naxi Para!", 13, false, Tema.YAZI_BEYAZ);
        bilgi.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton kesfetBtn = Tema.turkuazButon("Mağazayı Keşfet  →");
        kesfetBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        kesfetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        kesfetBtn.addActionListener(e -> {
            timer.stop();
            anaPencere.sayfaGoster(new MagazaPaneli(anaPencere));
        });

        kart.add(baslik);
        kart.add(Box.createVerticalStrut(10));
        kart.add(alt);
        kart.add(Box.createVerticalStrut(6));
        kart.add(bilgi);
        kart.add(Box.createVerticalStrut(16));
        kart.add(kesfetBtn);

    
        JPanel vitrinAlt = new JPanel(new BorderLayout(10, 10));
        vitrinAlt.setOpaque(false);
        vitrinAlt.add(Tema.etiket("✨ Vitrindeki Öne Çıkan Oyunlar", 16, true, Tema.YAZI_BEYAZ), BorderLayout.NORTH);

        JPanel ucKart = new JPanel(new GridLayout(1, 3, 14, 0));
        ucKart.setOpaque(false);
        List<Oyun> oyunlar = OyunDAO.oyunlariAra("", "Tümü");
        for (int i = 0; i < Math.min(3, oyunlar.size()); i++) {
            Oyun o = oyunlar.get(i);
            JPanel ok = new JPanel(new BorderLayout(8, 8));
            ok.setBackground(new Color(255, 255, 255, 235));
            ok.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
                new EmptyBorder(10, 10, 10, 10)
            ));

            JLabel imgLbl = new JLabel("", SwingConstants.CENTER);
            imgLbl.setPreferredSize(new Dimension(0, 115));
            ImageIcon ic = Tema.resimYukle(o.getGorselYolu(), 240, 115);
            if (ic != null) imgLbl.setIcon(ic);

            JPanel altBilgi = new JPanel(new BorderLayout());
            altBilgi.setOpaque(false);
            double fiyat = KampanyaServisi.indirimliFiyatGetir(o);
            altBilgi.add(Tema.etiket(o.getAd(), 14, true, Tema.YAZI_BEYAZ), BorderLayout.NORTH);
            altBilgi.add(Tema.etiket(String.format("%.2f TL", fiyat), 13, true, Tema.TURKUAZ_ACIK), BorderLayout.WEST);

            JButton inceleBtn = Tema.koyuButon("İncele");
            inceleBtn.addActionListener(e -> new OyunDetayPenceresi(anaPencere, o).setVisible(true));
            altBilgi.add(inceleBtn, BorderLayout.EAST);

            ok.add(imgLbl, BorderLayout.CENTER);
            ok.add(altBilgi, BorderLayout.SOUTH);
            ucKart.add(ok);
        }
        vitrinAlt.add(ucKart, BorderLayout.CENTER);

        add(kart, BorderLayout.NORTH);
        add(vitrinAlt, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        GradientPaint gp = new GradientPaint(0, 0, new Color(255, 228, 238), 0, getHeight(), new Color(224, 242, 254));
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        for (int i = 0; i < karX.length; i++) {
            g2.drawString("❄", karX[i], karY[i]);
        }
    }
}
