package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.dao.OyunDAO;
import com.naxi.model.Kullanici;
import com.naxi.model.Oyun;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ArkadaslarPaneli extends JPanel {
    public ArkadaslarPaneli(AnaPencere anaPencere) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ust.setBackground(Tema.ARKA_PLAN);
        ust.add(Tema.etiket("Arkadaşlarım", 22, true, Tema.TURKUAZ));

        JTextField ekleAlani = new JTextField(14);
        ekleAlani.setPreferredSize(new Dimension(170, 32));
        JButton ekleBtn = Tema.turkuazButon("Arkadaş Ekle");
        JButton hediyelerimBtn = Tema.koyuButon("Gönderdiğim Hediyeler");

        ekleBtn.addActionListener(e -> {
            String sonuc = KullaniciDAO.arkadasEkle(anaPencere.getAktifKullanici().getId(), ekleAlani.getText().trim());
            JOptionPane.showMessageDialog(this, sonuc);
            anaPencere.sayfaGoster(new ArkadaslarPaneli(anaPencere));
        });

        hediyelerimBtn.addActionListener(e -> {
            List<String> hediyeler = OyunDAO.gonderilenHediyelerGetir(anaPencere.getAktifKullanici().getId());
            String mesaj = hediyeler.isEmpty()
                ? "Henüz kimseye hediye göndermedin.\n(Not: Hediye ekledikten sonra Sepetim'den ödemeyi tamamlamalısın!)"
                : "Gönderdiğin Hediyeler:\n- " + String.join("\n- ", hediyeler);
            JOptionPane.showMessageDialog(this, mesaj);
        });

        ust.add(Box.createHorizontalStrut(15));
        ust.add(ekleAlani);
        ust.add(ekleBtn);
        ust.add(hediyelerimBtn);

        JPanel listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setBackground(Tema.ARKA_PLAN);

        List<Kullanici> arkadaslar = KullaniciDAO.arkadaslariGetir(anaPencere.getAktifKullanici().getId());
        for (Kullanici ark : arkadaslar) {
            JPanel satir = new JPanel(new BorderLayout());
            satir.setBackground(Tema.KART_ARKA_PLAN);
            satir.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
                new EmptyBorder(12, 15, 12, 15)
            ));
            satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            String durumYazi = ark.isCevrimici() ? "🟢 Çevrimiçi" : "⚪ Çevrimdışı";
            JLabel arkLbl = new JLabel(" " + ark.getKullaniciAdi() + "   (" + durumYazi + ")", AvatarCizici.avatarIkonu(ark.getAvatar(), 32), SwingConstants.LEFT);
            arkLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            arkLbl.setForeground(Tema.YAZI_BEYAZ);
            satir.add(arkLbl, BorderLayout.WEST);

            JButton oyunGorBtn = Tema.koyuButon("Oyunlarını Gör");
            oyunGorBtn.addActionListener(e -> {
                List<Oyun> oyunlar = OyunDAO.kutuphaneGetir(ark.getId());
                if (oyunlar.isEmpty()) {
                    JOptionPane.showMessageDialog(this, ark.getKullaniciAdi() + " henüz hiç oyun almamış.");
                } else {
                    StringBuilder sb = new StringBuilder(ark.getKullaniciAdi() + " adlı arkadaşının oyunları:\n");
                    for (Oyun o : oyunlar) sb.append("- ").append(o.getAd()).append("\n");
                    JOptionPane.showMessageDialog(this, sb.toString());
                }
            });
            satir.add(oyunGorBtn, BorderLayout.EAST);

            listePanel.add(satir);
            listePanel.add(Box.createVerticalStrut(10));
        }

        add(ust, BorderLayout.NORTH);
        add(new JScrollPane(listePanel), BorderLayout.CENTER);
    }
}
