package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.dao.OyunDAO;
import com.naxi.model.Kullanici;
import com.naxi.model.Oyun;
import com.naxi.model.SepetOgesi;
import com.naxi.service.KampanyaServisi;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class OyunDetayPenceresi extends JDialog {
    private JTextArea yorumlarAlani;
    private JLabel puanEtiketi;
    private Oyun oyun;

    public OyunDetayPenceresi(AnaPencere anaPencere, Oyun oyun) {
        super(anaPencere, oyun.getAd() + " - Detay", true);
        this.oyun = oyun;
        setSize(650, 680);
        setLocationRelativeTo(anaPencere);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Tema.ARKA_PLAN);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel gorselLbl = new JLabel("", SwingConstants.CENTER);
        gorselLbl.setPreferredSize(new Dimension(590, 185));
        gorselLbl.setOpaque(true);
        gorselLbl.setBackground(Tema.MENU_ARKA_PLAN);
        gorselLbl.setBorder(BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 2));

        ImageIcon ikon = Tema.resimYukle(oyun.getGorselYolu(), 590, 185);
        if (ikon != null) gorselLbl.setIcon(ikon);
        else {
            gorselLbl.setText(oyun.getAd());
            gorselLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
            gorselLbl.setForeground(Tema.TURKUAZ);
        }

        JPanel orta = new JPanel();
        orta.setLayout(new BoxLayout(orta, BoxLayout.Y_AXIS));
        orta.setBackground(Tema.ARKA_PLAN);

        JLabel baslik = Tema.etiket(oyun.getAd(), 21, true, Tema.TURKUAZ);
        puanEtiketi = Tema.etiket("", 13, true, Tema.YAZI_GRI);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        puanEtiketi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea aciklama = new JTextArea(oyun.getAciklama());
        aciklama.setWrapStyleWord(true);
        aciklama.setLineWrap(true);
        aciklama.setEditable(false);
        aciklama.setBackground(Tema.KART_ARKA_PLAN);
        aciklama.setForeground(Tema.YAZI_BEYAZ);
        aciklama.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        aciklama.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane aciklamaKaydir = new JScrollPane(aciklama);
        aciklamaKaydir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        aciklamaKaydir.setPreferredSize(new Dimension(590, 90));
        aciklamaKaydir.setAlignmentX(Component.LEFT_ALIGNMENT);

        double indirimli = KampanyaServisi.indirimliFiyatGetir(oyun);
        String etiket = KampanyaServisi.indirimEtiketiGetir(oyun);
        String fiyatYazi = etiket.isEmpty()
            ? String.format("Fiyat: %.2f TL", oyun.getFiyat())
            : String.format("Fiyat: %.2f TL  (%s -> Eski: %.2f TL)", indirimli, etiket, oyun.getFiyat());
        JLabel fiyatLbl = Tema.etiket(fiyatYazi, 15, true, Tema.INDIRIM_YESIL);
        fiyatLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Yorumlar Bölümü
        JLabel yorumBaslik = Tema.etiket("Oyuncu Yorumları", 14, true, Tema.YAZI_BEYAZ);
        yorumBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        yorumlarAlani = new JTextArea();
        yorumlarAlani.setEditable(false);
        yorumlarAlani.setBackground(Tema.KART_ARKA_PLAN);
        yorumlarAlani.setForeground(Tema.YAZI_BEYAZ);
        yorumlarAlani.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        yorumlarAlani.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane yorumKaydir = new JScrollPane(yorumlarAlani);
        yorumKaydir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        yorumKaydir.setPreferredSize(new Dimension(590, 105));
        yorumKaydir.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel yorumYazPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        yorumYazPanel.setBackground(Tema.ARKA_PLAN);
        yorumYazPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JComboBox<Integer> puanKutusu = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        JTextField yorumKutusu = new JTextField(26);
        JButton yorumBtn = Tema.koyuButon("Puanla & Yorumla");

        yorumBtn.addActionListener(e -> {
            String y = yorumKutusu.getText().trim();
            if (y.isEmpty()) return;
            OyunDAO.yorumEkle(oyun.getId(), anaPencere.getAktifKullanici().getId(), (Integer) puanKutusu.getSelectedItem(), y);
            yorumKutusu.setText("");
            yorumlariYenile();
        });

        yorumYazPanel.add(Tema.etiket("Yıldız:", 12, true, Tema.YAZI_BEYAZ));
        yorumYazPanel.add(puanKutusu);
        yorumYazPanel.add(yorumKutusu);
        yorumYazPanel.add(yorumBtn);

        orta.add(baslik);
        orta.add(puanEtiketi);
        orta.add(Box.createVerticalStrut(6));
        orta.add(aciklamaKaydir);
        orta.add(Box.createVerticalStrut(8));
        orta.add(fiyatLbl);
        orta.add(Box.createVerticalStrut(10));
        orta.add(yorumBaslik);
        orta.add(yorumKaydir);
        orta.add(yorumYazPanel);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setBackground(Tema.ARKA_PLAN);
        JButton istekBtn = Tema.koyuButon("İstek Listesine Ekle");
        JButton hediyeBtn = Tema.koyuButon("Arkadaşa Hediye Et");
        JButton sepetBtn = Tema.turkuazButon("Sepete Ekle");

        istekBtn.addActionListener(e -> {
            OyunDAO.istekListesineEkle(anaPencere.getAktifKullanici().getId(), oyun.getId());
            JOptionPane.showMessageDialog(this, "İstek listesine eklendi!");
        });
        sepetBtn.addActionListener(e -> {
            if (OyunDAO.oyunaSahipMi(anaPencere.getAktifKullanici().getId(), oyun.getId())) {
                JOptionPane.showMessageDialog(this, "Bu oyuna zaten sahipsin!");
                return;
            }
            anaPencere.sepeteEkle(new SepetOgesi(oyun, null));
            dispose();
        });
        hediyeBtn.addActionListener(e -> {
            List<Kullanici> arkadaslar = KullaniciDAO.arkadaslariGetir(anaPencere.getAktifKullanici().getId());
            if (arkadaslar.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Henüz ekli arkadaşın yok.");
                return;
            }
            Kullanici secilen = (Kullanici) JOptionPane.showInputDialog(
                this, "Hangi arkadaşına hediye etmek istersin?", "Hediye Et",
                JOptionPane.QUESTION_MESSAGE, null, arkadaslar.toArray(), arkadaslar.get(0)
            );
            if (secilen != null) {
                if (OyunDAO.oyunaSahipMi(secilen.getId(), oyun.getId())) {
                    JOptionPane.showMessageDialog(this, secilen.getKullaniciAdi() + " bu oyuna zaten sahip!");
                    return;
                }
                anaPencere.sepeteEkle(new SepetOgesi(oyun, secilen));
                dispose();
            }
        });

        alt.add(istekBtn);
        alt.add(hediyeBtn);
        alt.add(sepetBtn);

        panel.add(gorselLbl, BorderLayout.NORTH);
        panel.add(orta, BorderLayout.CENTER);
        panel.add(alt, BorderLayout.SOUTH);
        add(panel);

        yorumlariYenile();
    }

    private void yorumlariYenile() {
        double ort = OyunDAO.ortalamaPuanGetir(oyun.getId());
        String puanMetni = ort > 0 ? String.format("★ %.1f / 5.0", ort) : "Henüz puanlanmadı";
        puanEtiketi.setText("Kategori: " + oyun.getKategori() + "  |  Mod: " + oyun.getOyuncuModu() + "  |  " + puanMetni);

        List<String> liste = OyunDAO.yorumlariGetir(oyun.getId());
        yorumlarAlani.setText(liste.isEmpty() ? "Henüz yorum yok. İlk yorumu sen yap!" : String.join("\n", liste));
    }
}
