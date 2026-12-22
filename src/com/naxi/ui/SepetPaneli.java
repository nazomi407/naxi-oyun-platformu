package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.model.SepetOgesi;
import com.naxi.service.KampanyaServisi;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SepetPaneli extends JPanel {
    private AnaPencere anaPencere;
    private JCheckBox naxiKullanKutusu;
    private JLabel ozetEtiketi;
    private double araToplam = 0;
    private int kuponOrani = 0;

    public SepetPaneli(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(Tema.etiket("Sepetim ve Ödeme", 22, true, Tema.TURKUAZ), BorderLayout.NORTH);

        List<SepetOgesi> sepet = anaPencere.getSepet();
        JPanel listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setBackground(Tema.ARKA_PLAN);

        if (sepet.isEmpty()) {
            listePanel.add(Tema.etiket("Sepetin şu an boş.", 14, false, Tema.YAZI_GRI));
        } else {
            for (int i = 0; i < sepet.size(); i++) {
                SepetOgesi oge = sepet.get(i);
                double fiyat = KampanyaServisi.indirimliFiyatGetir(oge.getOyun());
                araToplam += fiyat;

                JPanel satir = new JPanel(new BorderLayout());
                satir.setBackground(Tema.KART_ARKA_PLAN);
                satir.setBorder(new EmptyBorder(12, 15, 12, 15));
                satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

                String bilgi = oge.getOyun().getAd()
                    + (oge.isHediyeMi() ? "  🎁 [Hediye -> " + oge.getHediyeKisi().getKullaniciAdi() + "]" : "")
                    + String.format("  (%.2f TL)", fiyat);

                satir.add(Tema.etiket(bilgi, 14, true, Tema.YAZI_BEYAZ), BorderLayout.WEST);

                int index = i;
                JButton silBtn = Tema.koyuButon("Çıkar");
                silBtn.addActionListener(e -> {
                    Integer hediyeId = oge.isHediyeMi() ? oge.getHediyeKisi().getId() : null;
                    OyunDAO.sepettenCikarDB(anaPencere.getAktifKullanici().getId(), oge.getOyun().getId(), hediyeId);
                    sepet.remove(index);
                    anaPencere.sepetEtiketiGuncelle();
                    anaPencere.sayfaGoster(new SepetPaneli(anaPencere));
                });
                satir.add(silBtn, BorderLayout.EAST);

                listePanel.add(satir);
                listePanel.add(Box.createVerticalStrut(8));
            }
        }

        JPanel altPanel = new JPanel();
        altPanel.setLayout(new BoxLayout(altPanel, BoxLayout.Y_AXIS));
        altPanel.setBackground(Tema.KART_ARKA_PLAN);
        altPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Kupon Kodu Satırı
        JPanel kuponPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kuponPanel.setBackground(Tema.KART_ARKA_PLAN);
        kuponPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField kuponAlani = new JTextField(12);
        JButton kuponBtn = Tema.koyuButon("🎟️ Kupon Uygula");
        kuponBtn.setEnabled(!sepet.isEmpty());
        kuponBtn.addActionListener(e -> {
            String kod = kuponAlani.getText().trim().toUpperCase();
            if (kod.equals("NAXI10")) kuponOrani = 10;
            else if (kod.equals("HOSGELDIN")) kuponOrani = 15;
            else if (kod.equals("KIS20")) kuponOrani = 20;
            else {
                JOptionPane.showMessageDialog(this, "Geçersiz kupon! (Örnek: NAXI10, HOSGELDIN, KIS20)");
                return;
            }
            JOptionPane.showMessageDialog(this, "%" + kuponOrani + " ekstra kupon indirimi uygulandı!");
            ozetiGuncelle();
        });
        kuponPanel.add(Tema.etiket("İndirim Kuponu:", 13, true, Tema.YAZI_BEYAZ));
        kuponPanel.add(kuponAlani);
        kuponPanel.add(kuponBtn);

        double mevcutNaxi = anaPencere.getAktifKullanici().getNaxiPara();
        naxiKullanKutusu = new JCheckBox(String.format("Naxi Para Kullan (Bakiyen: %.2f TL)", mevcutNaxi));
        naxiKullanKutusu.setBackground(Tema.KART_ARKA_PLAN);
        naxiKullanKutusu.setForeground(Tema.TURKUAZ_ACIK);
        naxiKullanKutusu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        naxiKullanKutusu.setEnabled(!sepet.isEmpty() && mevcutNaxi > 0);
        naxiKullanKutusu.addActionListener(e -> ozetiGuncelle());

        ozetEtiketi = Tema.etiket("", 15, true, Tema.YAZI_BEYAZ);
        JButton odeBtn = Tema.turkuazButon("Ödemeyi Tamamla (Simüle)");
        odeBtn.setEnabled(!sepet.isEmpty());

        odeBtn.addActionListener(e -> {
            double kuponluTutar = araToplam * (100 - kuponOrani) / 100.0;
            double kullanilanNaxi = naxiKullanKutusu.isSelected() ? Math.min(kuponluTutar, mevcutNaxi) : 0;
            double odenecek = kuponluTutar - kullanilanNaxi;
            double kazanilan = KampanyaServisi.kazanilanNaxiParaHesapla(odenecek);

            if (OyunDAO.siparisTamamla(anaPencere.getAktifKullanici(), sepet, odenecek, kullanilanNaxi, kazanilan)) {
                sepet.clear();
                anaPencere.sepetEtiketiGuncelle();
                anaPencere.bakiyeYenile();
                JOptionPane.showMessageDialog(this, String.format(
                    "Ödeme tamamlandı!\nÖdenen: %.2f TL\nKazanılan Naxi Para: %.2f TL", odenecek, kazanilan
                ));
                anaPencere.sayfaGoster(new OyunlarimPaneli(anaPencere));
            } else {
                JOptionPane.showMessageDialog(this, "Sipariş sırasında bir hata oluştu.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        ozetiGuncelle();
        altPanel.add(kuponPanel);
        altPanel.add(Box.createVerticalStrut(10));
        altPanel.add(naxiKullanKutusu);
        altPanel.add(Box.createVerticalStrut(10));
        altPanel.add(ozetEtiketi);
        altPanel.add(Box.createVerticalStrut(12));
        altPanel.add(odeBtn);

        add(new JScrollPane(listePanel), BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);
    }

    private void ozetiGuncelle() {
        double mevcutNaxi = anaPencere.getAktifKullanici().getNaxiPara();
        double kuponluTutar = araToplam * (100 - kuponOrani) / 100.0;
        double kullanilanNaxi = naxiKullanKutusu.isSelected() ? Math.min(kuponluTutar, mevcutNaxi) : 0;
        double odenecek = kuponluTutar - kullanilanNaxi;
        double kazanilan = KampanyaServisi.kazanilanNaxiParaHesapla(odenecek);
        String kuponYazi = kuponOrani > 0 ? " (Kupon: -%" + kuponOrani + ")" : "";
        ozetEtiketi.setText(String.format(
            "Ara Toplam: %.2f TL%s  |  Ödenecek: %.2f TL  |  Kazanılacak Naxi Para: %.2f TL",
            araToplam, kuponYazi, odenecek, kazanilan
        ));
    }
}
