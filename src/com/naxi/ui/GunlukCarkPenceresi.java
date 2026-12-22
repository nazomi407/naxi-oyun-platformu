package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.model.Kullanici;
import java.awt.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class GunlukCarkPenceresi extends JDialog {
    private double aci = 0;
    private double hiz = 0;
    private boolean donuyor = false;
    private final int[] oduller = {5, 10, 15, 20, 25, 30};
    private final Color[] renkler = {
        new Color(244, 114, 140), new Color(251, 146, 60), new Color(103, 232, 249),
        new Color(249, 168, 212), new Color(253, 186, 116), new Color(52, 211, 153)
    };
    private Timer timer;

    public GunlukCarkPenceresi(AnaPencere anaPencere) {
        super(anaPencere, "🎁 Günlük Naxi Para Çarkı", true);
        setSize(440, 500);
        setLocationRelativeTo(anaPencere);
        setResizable(false);

        Kullanici k = anaPencere.getAktifKullanici();
        boolean hakkiVar = KullaniciDAO.carkCevirebilirMi(k.getId());

        JPanel ana = new JPanel(new BorderLayout(10, 10));
        ana.setBackground(Tema.ARKA_PLAN);
        ana.setBorder(new EmptyBorder(15, 20, 20, 20));

        JLabel baslik = Tema.etiket("🎁 Günlük Şans Çarkı", 22, true, Tema.TURKUAZ);
        baslik.setHorizontalAlignment(SwingConstants.CENTER);
        ana.add(baslik, BorderLayout.NORTH);

        JPanel carkTuval = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = getWidth() / 2, cy = getHeight() / 2 + 10, r = 145;
                int dilimAci = 360 / oduller.length;

                for (int i = 0; i < oduller.length; i++) {
                    g2.setColor(renkler[i]);
                    int baslangic = (int) Math.round(aci + i * dilimAci);
                    g2.fillArc(cx - r, cy - r, r * 2, r * 2, baslangic, dilimAci);

                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawArc(cx - r, cy - r, r * 2, r * 2, baslangic, dilimAci);

                    double ortaRad = Math.toRadians(baslangic + dilimAci / 2.0);
                    int tx = cx + (int) (Math.cos(ortaRad) * (r * 0.62));
                    int ty = cy - (int) (Math.sin(ortaRad) * (r * 0.62));
                    g2.setColor(new Color(45, 35, 46));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                    g2.drawString(oduller[i] + " TL", tx - 20, ty + 6);
                }

                // Orta düğme
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 22, cy - 22, 44, 44);
                g2.setColor(Tema.TURKUAZ);
                g2.drawOval(cx - 22, cy - 22, 44, 44);

                // Üstteki ok (kazananı gösterir)
                g2.setColor(new Color(234, 88, 12));
                g2.fillPolygon(new int[]{cx, cx - 14, cx + 14}, new int[]{cy - r + 8, cy - r - 18, cy - r - 18}, 3);
            }
        };
        carkTuval.setBackground(Tema.ARKA_PLAN);
        ana.add(carkTuval, BorderLayout.CENTER);

        JButton cevirBtn = Tema.turkuazButon(hakkiVar ? "🎡 Çarkı Çevir!" : "Bugünkü Hakkını Kullandın");
        cevirBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cevirBtn.setEnabled(hakkiVar);

        timer = new Timer(20, e -> {
            if (!donuyor) return;
            aci = (aci + hiz) % 360;
            hiz *= 0.97;
            carkTuval.repaint();
            if (hiz < 0.35) {
                donuyor = false;
                timer.stop();
                // Üst ok 90 derecede durur
                double fark = (90 - aci + 360) % 360;
                int index = (int) (fark / (360.0 / oduller.length)) % oduller.length;
                int kazanc = oduller[index];
                KullaniciDAO.carkOduluVer(k.getId(), kazanc);
                k.setNaxiPara(k.getNaxiPara() + kazanc);
                anaPencere.bakiyeYenile();
                cevirBtn.setText("Bugün +" + kazanc + " TL Kazandın!");
                JOptionPane.showMessageDialog(this, "Tebrikler! Günlük Çarktan " + kazanc + " TL Naxi Para kazandın!");
            }
        });

        cevirBtn.addActionListener(e -> {
            if (donuyor) return;
            cevirBtn.setEnabled(false);
            hiz = 18 + new Random().nextDouble() * 12;
            donuyor = true;
            timer.start();
        });

        ana.add(cevirBtn, BorderLayout.SOUTH);
        add(ana);
    }
}
