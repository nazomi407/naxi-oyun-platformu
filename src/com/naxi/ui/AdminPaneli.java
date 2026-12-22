package com.naxi.ui;

import com.naxi.dao.OyunDAO;
import com.naxi.model.Oyun;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AdminPaneli extends JPanel {
    public AdminPaneli(AnaPencere anaPencere) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        add(Tema.etiket("👑 Admin Paneli - Oyun Yönetimi", 22, true, Tema.TURKUAZ), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBackground(Tema.KART_ARKA_PLAN);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JTextField adAlani = new JTextField();
        JComboBox<String> katKutusu = new JComboBox<>(new String[]{"Aksiyon", "RPG", "Strateji", "Simülasyon", "Korku", "Spor", "Bulmaca"});
        JTextField fiyatAlani = new JTextField("250");
        JTextField modAlani = new JTextField("Tek Oyunculu");
        JTextField gorselAlani = new JTextField("cyber.jpeg");
        JTextField aciklamaAlani = new JTextField();
        JCheckBox indirimKutusu = new JCheckBox("Ayın 12 ve 24'ünde %30 İndirimli");
        indirimKutusu.setBackground(Tema.KART_ARKA_PLAN);

        form.add(Tema.etiket("Oyun Adı:", 13, true, Tema.YAZI_BEYAZ)); form.add(adAlani);
        form.add(Tema.etiket("Kategori:", 13, true, Tema.YAZI_BEYAZ)); form.add(katKutusu);
        form.add(Tema.etiket("Fiyat (TL):", 13, true, Tema.YAZI_BEYAZ)); form.add(fiyatAlani);
        form.add(Tema.etiket("Oyuncu Modu:", 13, true, Tema.YAZI_BEYAZ)); form.add(modAlani);
        form.add(Tema.etiket("Görsel Dosya Adı (images/):", 13, true, Tema.YAZI_BEYAZ)); form.add(gorselAlani);
        form.add(Tema.etiket("Açıklama:", 13, true, Tema.YAZI_BEYAZ)); form.add(aciklamaAlani);
        form.add(indirimKutusu);

        JButton ekleBtn = Tema.turkuazButon("Yeni Oyunu Mağazaya Ekle");
        ekleBtn.addActionListener(e -> {
            try {
                double fiyat = Double.parseDouble(fiyatAlani.getText().trim());
                boolean ok = OyunDAO.yeniOyunEkle(
                    adAlani.getText().trim(), aciklamaAlani.getText().trim(),
                    (String) katKutusu.getSelectedItem(), fiyat,
                    gorselAlani.getText().trim(), indirimKutusu.isSelected(), modAlani.getText().trim()
                );
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Oyun mağazaya eklendi!");
                    anaPencere.sayfaGoster(new AdminPaneli(anaPencere));
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Geçerli bir fiyat gir.");
            }
        });
        form.add(ekleBtn);

        // Mevcut Oyun Fiyatı Güncelleme
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        alt.setBackground(Tema.KART_ARKA_PLAN);
        alt.setBorder(BorderFactory.createLineBorder(Tema.TURKUAZ_KOYU, 1));
        List<Oyun> oyunlar = OyunDAO.oyunlariAra("", "Tümü");
        JComboBox<String> oyunSec = new JComboBox<>();
        for (Oyun o : oyunlar) oyunSec.addItem(o.getId() + " - " + o.getAd() + " (" + o.getFiyat() + " TL)");
        JTextField yeniFiyatAlani = new JTextField(6);
        JCheckBox yeniAylik = new JCheckBox("Aylık %30");
        yeniAylik.setBackground(Tema.KART_ARKA_PLAN);
        JButton guncelleBtn = Tema.koyuButon("Fiyatı Güncelle");

        guncelleBtn.addActionListener(e -> {
            try {
                String secilen = (String) oyunSec.getSelectedItem();
                int id = Integer.parseInt(secilen.split(" - ")[0]);
                double yf = Double.parseDouble(yeniFiyatAlani.getText().trim());
                if (OyunDAO.oyunFiyatGuncelle(id, yf, yeniAylik.isSelected())) {
                    JOptionPane.showMessageDialog(this, "Fiyat güncellendi!");
                    anaPencere.sayfaGoster(new AdminPaneli(anaPencere));
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Geçerli fiyat gir.");
            }
        });

        alt.add(Tema.etiket("Fiyat Güncelle:", 13, true, Tema.YAZI_BEYAZ));
        alt.add(oyunSec);
        alt.add(yeniFiyatAlani);
        alt.add(yeniAylik);
        alt.add(guncelleBtn);

        add(form, BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
    }
}
