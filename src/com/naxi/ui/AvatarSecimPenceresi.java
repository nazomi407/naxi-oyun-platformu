package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.model.Kullanici;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AvatarSecimPenceresi extends JDialog {
    public AvatarSecimPenceresi(AnaPencere anaPencere, Runnable onSecildi) {
        super(anaPencere, "🎨 2D Avatarını Seç", true);
        setSize(480, 380);
        setLocationRelativeTo(anaPencere);
        setResizable(false);

        Kullanici k = anaPencere.getAktifKullanici();
        JPanel ana = new JPanel(new BorderLayout(12, 12));
        ana.setBackground(Tema.ARKA_PLAN);
        ana.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel baslik = Tema.etiket("Bir 2D Avatar Seç", 20, true, Tema.TURKUAZ);
        baslik.setHorizontalAlignment(SwingConstants.CENTER);
        ana.add(baslik, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12));
        grid.setBackground(Tema.ARKA_PLAN);

        for (String av : AvatarCizici.AVATARLAR) {
            boolean secili = av.equals(k.getAvatar());
            JButton kart = new JButton(av, AvatarCizici.avatarIkonu(av, 72));
            kart.setVerticalTextPosition(SwingConstants.BOTTOM);
            kart.setHorizontalTextPosition(SwingConstants.CENTER);
            kart.setFont(new Font("Segoe UI", Font.BOLD, 14));
            kart.setForeground(Tema.YAZI_BEYAZ);
            kart.setBackground(secili ? new Color(255, 237, 213) : Tema.KART_ARKA_PLAN);
            kart.setFocusPainted(false);
            kart.setCursor(new Cursor(Cursor.HAND_CURSOR));
            kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(secili ? Tema.TURKUAZ_ACIK : Tema.TURKUAZ_KOYU, secili ? 3 : 1),
                new EmptyBorder(10, 10, 10, 10)
            ));

            kart.addActionListener(e -> {
                KullaniciDAO.avatarGuncelle(k.getId(), av);
                k.setAvatar(av);
                anaPencere.bakiyeYenile();
                if (onSecildi != null) onSecildi.run();
                dispose();
            });
            grid.add(kart);
        }

        ana.add(grid, BorderLayout.CENTER);
        add(ana);
    }
}
