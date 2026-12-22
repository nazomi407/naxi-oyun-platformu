package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.model.Oyun;
import com.naxi.model.SepetOgesi;
import com.naxi.service.KampanyaServisi;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MagazaPaneli extends JPanel {
    private AnaPencere anaPencere;
    private JPanel oyunGrid;
    private JTextField aramaAlani;
    private JComboBox<String> kategoriKutusu;
    private JComboBox<String> siralamaKutusu;

    public MagazaPaneli(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        setLayout(new BorderLayout(12, 12));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Üst Kısım: Kış/Kampanya Afişi + Arama Çubuğu
        JPanel ustKapsayici = new JPanel();
        ustKapsayici.setLayout(new BoxLayout(ustKapsayici, BoxLayout.Y_AXIS));
        ustKapsayici.setBackground(Tema.ARKA_PLAN);

        JPanel afis = new JPanel(new BorderLayout());
        afis.setBackground(new Color(255, 237, 213));
        afis.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
            new EmptyBorder(10, 15, 10, 15)
        ));
        String afisMetni = KampanyaServisi.kisIndirimiAktifMi()
            ? "❄ KIŞ İNDİRİMİ AKTİF! Tüm oyunlarda %25 indirim + her 100 TL'ye 10 TL Naxi Para!"
            : KampanyaServisi.aylikIndirimGunuMu()
            ? "🎉 AYIN FIRSAT GÜNÜ! Seçili oyunlarda %30 indirim fırsatını kaçırma!"
            : "❄ Kış İndirimi: 28 Aralık - 7 Ocak (%25) | Ayın 12 ve 24'ünde seçili oyunlarda %30 İndirim!";
        afis.add(Tema.etiket(afisMetni, 13, true, Tema.TURKUAZ_ACIK), BorderLayout.WEST);

        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        ustPanel.setBackground(Tema.ARKA_PLAN);
        JLabel baslik = Tema.etiket("Mağaza", 22, true, Tema.TURKUAZ);
        aramaAlani = new JTextField(16);
        aramaAlani.setPreferredSize(new Dimension(190, 32));
        kategoriKutusu = new JComboBox<>(new String[]{"Tümü", "Aksiyon", "RPG", "Strateji", "Simülasyon", "Korku", "Spor", "Bulmaca"});
        kategoriKutusu.setPreferredSize(new Dimension(120, 32));
        siralamaKutusu = new JComboBox<>(new String[]{"Varsayılan", "Fiyat: Artan", "Fiyat: Azalan"});
        siralamaKutusu.setPreferredSize(new Dimension(125, 32));
        JButton araBtn = Tema.turkuazButon("Ara / Filtrele");
        araBtn.addActionListener(e -> oyunlariYukle());

        ustPanel.add(baslik);
        ustPanel.add(Box.createHorizontalStrut(10));
        ustPanel.add(aramaAlani);
        ustPanel.add(kategoriKutusu);
        ustPanel.add(siralamaKutusu);
        ustPanel.add(araBtn);

        ustKapsayici.add(afis);
        ustKapsayici.add(ustPanel);

        oyunGrid = new JPanel(new GridLayout(0, 2, 16, 16));
        oyunGrid.setBackground(Tema.ARKA_PLAN);

        JScrollPane kaydirma = new JScrollPane(oyunGrid);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Tema.ARKA_PLAN);
        kaydirma.getVerticalScrollBar().setUnitIncrement(24); // Hızlı ve akıcı mouse scroll

        add(ustKapsayici, BorderLayout.NORTH);
        add(kaydirma, BorderLayout.CENTER);

        oyunlariYukle();
    }

    private void oyunlariYukle() {
        oyunGrid.removeAll();
        List<Oyun> oyunlar = OyunDAO.oyunlariAra(aramaAlani.getText(), (String) kategoriKutusu.getSelectedItem(), (String) siralamaKutusu.getSelectedItem());
        for (Oyun o : oyunlar) {
            oyunGrid.add(oyunKartiOlustur(o));
        }
        oyunGrid.revalidate();
        oyunGrid.repaint();
    }

    private JPanel oyunKartiOlustur(Oyun oyun) {
        JPanel kart = new JPanel(new BorderLayout(10, 10));
        kart.setBackground(Tema.KART_ARKA_PLAN);
        kart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
            new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel kapak = new JLabel("", SwingConstants.CENTER);
        kapak.setPreferredSize(new Dimension(0, 145));
        kapak.setOpaque(true);
        kapak.setBackground(Tema.MENU_ARKA_PLAN);
        ImageIcon ikon = Tema.resimYukle(oyun.getGorselYolu(), 340, 145);
        if (ikon != null) {
            kapak.setIcon(ikon);
        } else {
            kapak.setText(oyun.getAd());
            kapak.setFont(new Font("Segoe UI", Font.BOLD, 16));
            kapak.setForeground(Tema.TURKUAZ);
        }

        JPanel orta = new JPanel();
        orta.setLayout(new BoxLayout(orta, BoxLayout.Y_AXIS));
        orta.setBackground(Tema.KART_ARKA_PLAN);
        orta.add(Tema.etiket(oyun.getAd(), 16, true, Tema.YAZI_BEYAZ));
        orta.add(Tema.etiket(oyun.getKategori() + "  •  " + oyun.getOyuncuModu(), 12, false, Tema.YAZI_GRI));

        double indirimli = KampanyaServisi.indirimliFiyatGetir(oyun);
        String etiket = KampanyaServisi.indirimEtiketiGetir(oyun);
        JLabel fiyatLbl;
        if (etiket.isEmpty()) {
            fiyatLbl = Tema.etiket(String.format("%.2f TL", oyun.getFiyat()), 15, true, Tema.TURKUAZ_ACIK);
        } else {
            fiyatLbl = new JLabel(String.format("<html><strike>%.2f TL</strike> &nbsp; <b>%.2f TL</b> <font color='#EA580C'>(%s)</font></html>",
                oyun.getFiyat(), indirimli, etiket));
            fiyatLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }
        orta.add(Box.createVerticalStrut(6));
        orta.add(fiyatLbl);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alt.setBackground(Tema.KART_ARKA_PLAN);
        JButton detayBtn = Tema.koyuButon("Detay");
        JButton sepetBtn = Tema.turkuazButon("Sepete Ekle");

        detayBtn.addActionListener(e -> new OyunDetayPenceresi(anaPencere, oyun).setVisible(true));
        sepetBtn.addActionListener(e -> {
            if (OyunDAO.oyunaSahipMi(anaPencere.getAktifKullanici().getId(), oyun.getId())) {
                JOptionPane.showMessageDialog(this, "Bu oyuna zaten sahipsin!");
                return;
            }
            anaPencere.sepeteEkle(new SepetOgesi(oyun, null));
        });

        alt.add(detayBtn);
        alt.add(sepetBtn);

        kart.add(kapak, BorderLayout.NORTH);
        kart.add(orta, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);
        return kart;
    }
}