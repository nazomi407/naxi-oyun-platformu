package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.dao.OyunDAO;
import com.naxi.model.Kullanici;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HesabimPaneli extends JPanel {
    public HesabimPaneli(AnaPencere anaPencere) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        Kullanici k = anaPencere.getAktifKullanici();
        add(Tema.etiket("Hesabım", 24, true, Tema.TURKUAZ), BorderLayout.NORTH);

        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setBackground(Tema.ARKA_PLAN);

        // Profil & Avatar Kartı
        JPanel profilKart = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        profilKart.setBackground(Tema.KART_ARKA_PLAN);
        profilKart.setBorder(BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1));
        profilKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        profilKart.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilKart.add(new JLabel(AvatarCizici.avatarIkonu(k.getAvatar(), 44)));
        profilKart.add(Tema.etiket(k.getKullaniciAdi(), 18, true, Tema.YAZI_BEYAZ));
        profilKart.add(Tema.etiket(String.format("   |   Naxi Para: %.2f TL", k.getNaxiPara()), 16, true, Tema.TURKUAZ_ACIK));

        JButton avatarBtn = Tema.turkuazButon("🎨 Avatar Değiştir");
        avatarBtn.addActionListener(e -> new AvatarSecimPenceresi(anaPencere, () -> {
            anaPencere.sayfaGoster(new HesabimPaneli(anaPencere));
        }).setVisible(true));
        profilKart.add(Box.createHorizontalStrut(15));
        profilKart.add(avatarBtn);

        // Başarım Rozetleri
        JPanel rozetKart = new JPanel();
        rozetKart.setLayout(new BoxLayout(rozetKart, BoxLayout.Y_AXIS));
        rozetKart.setBackground(Tema.KART_ARKA_PLAN);
        rozetKart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
            new EmptyBorder(12, 15, 12, 15)
        ));
        rozetKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetKart.add(Tema.etiket("Başarım Rozetlerim", 16, true, Tema.TURKUAZ));
        rozetKart.add(Box.createVerticalStrut(6));
        for (String r : OyunDAO.basarimlarGetir(k.getId(), k.getNaxiPara())) {
            rozetKart.add(Tema.etiket("• " + r, 13, false, Tema.YAZI_BEYAZ));
        }

        // Sipariş Geçmişi
        JPanel siparisKart = new JPanel(new BorderLayout(8, 8));
        siparisKart.setBackground(Tema.KART_ARKA_PLAN);
        siparisKart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
            new EmptyBorder(12, 15, 12, 15)
        ));
        siparisKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        siparisKart.add(Tema.etiket("Sipariş Geçmişim", 16, true, Tema.TURKUAZ), BorderLayout.NORTH);

        JTextArea siparisAlani = new JTextArea();
        siparisAlani.setEditable(false);
        siparisAlani.setBackground(Tema.ARKA_PLAN);
        siparisAlani.setForeground(Tema.YAZI_BEYAZ);
        siparisAlani.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        List<String> gecmis = OyunDAO.siparisGecmisiGetir(k.getId());
        siparisAlani.setText(gecmis.isEmpty() ? "Henüz siparişin yok." : String.join("\n", gecmis));
        JScrollPane kaydir = new JScrollPane(siparisAlani);
        kaydir.setPreferredSize(new Dimension(0, 180));
        siparisKart.add(kaydir, BorderLayout.CENTER);

        icerik.add(profilKart);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(rozetKart);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(siparisKart);

        add(icerik, BorderLayout.CENTER);
    }
}
