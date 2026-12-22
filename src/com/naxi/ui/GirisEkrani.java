package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.model.Kullanici;
import java.awt.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class GirisEkrani extends JFrame {

    public GirisEkrani() {
        setTitle("Naxi - Giriş Yap");
        setSize(430, 410);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel anaPanel = new JPanel(new GridBagLayout());
        anaPanel.setBackground(Tema.ARKA_PLAN);
        anaPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridx = 0;

        JLabel baslik = Tema.etiket("NAXI", 32, true, Tema.TURKUAZ);
        baslik.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        anaPanel.add(baslik, gbc);

        JLabel altBaslik = Tema.etiket("Oyun Dünyasına Hoş Geldin", 13, false, Tema.YAZI_GRI);
        altBaslik.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        anaPanel.add(altBaslik, gbc);

        gbc.gridy = 2;
        anaPanel.add(Tema.etiket("Kullanıcı Adı", 12, true, Tema.YAZI_BEYAZ), gbc);

        JTextField adAlani = new JTextField();
        adAlani.setPreferredSize(new Dimension(250, 34));
        gbc.gridy = 3;
        anaPanel.add(adAlani, gbc);

        gbc.gridy = 4;
        anaPanel.add(Tema.etiket("Şifre", 12, true, Tema.YAZI_BEYAZ), gbc);

        JPasswordField sifreAlani = new JPasswordField();
        sifreAlani.setPreferredSize(new Dimension(250, 34));
        gbc.gridy = 5;
        anaPanel.add(sifreAlani, gbc);

        JPanel butonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        butonPanel.setBackground(Tema.ARKA_PLAN);
        JButton girisBtn = Tema.turkuazButon("Giriş Yap");
        JButton kayitBtn = Tema.koyuButon("Kayıt Ol");
        butonPanel.add(girisBtn);
        butonPanel.add(kayitBtn);

        gbc.gridy = 6;
        gbc.insets = new Insets(14, 0, 6, 0);
        anaPanel.add(butonPanel, gbc);

        JButton unuttumBtn = new JButton("Şifremi Unuttum (E-posta ile Yenile)");
        unuttumBtn.setBorderPainted(false);
        unuttumBtn.setContentAreaFilled(false);
        unuttumBtn.setForeground(Tema.TURKUAZ_ACIK);
        unuttumBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        unuttumBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        anaPanel.add(unuttumBtn, gbc);

        girisBtn.addActionListener(e -> {
            String ad = adAlani.getText().trim();
            String sifre = new String(sifreAlani.getPassword());
            Kullanici k = KullaniciDAO.girisYap(ad, sifre);
            if (k != null) {
                dispose();
                new AnaPencere(k).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Kullanıcı adı veya şifre hatalı!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        kayitBtn.addActionListener(e -> {
            String ad = adAlani.getText().trim();
            String sifre = new String(sifreAlani.getPassword());
            if (ad.isEmpty() || sifre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Önce kullanıcı adı ve şifre alanlarını doldur.");
                return;
            }
            String email = JOptionPane.showInputDialog(this, "E-posta adresini gir (şifre sıfırlama için):");
            if (email == null || email.trim().isEmpty() || !email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Geçerli bir e-posta girmelisin.");
                return;
            }
            if (KullaniciDAO.kayitOl(ad, sifre, email.trim())) {
                JOptionPane.showMessageDialog(this, "Kayıt başarılı! Şimdi giriş yapabilirsin.");
            } else {
                JOptionPane.showMessageDialog(this, "Bu kullanıcı adı veya e-posta zaten kayıtlı.");
            }
        });

        unuttumBtn.addActionListener(e -> {
            String email = JOptionPane.showInputDialog(this, "Kayıtlı e-posta adresini gir (örn: nazli@naxi.com):");
            if (email == null || email.trim().isEmpty()) return;
            email = email.trim();
            if (!KullaniciDAO.epostaVarMi(email)) {
                JOptionPane.showMessageDialog(this, "Bu e-posta adresine kayıtlı hesap bulunamadı.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int kod = 100000 + new Random().nextInt(900000);
            JOptionPane.showMessageDialog(this, "E-posta Simülasyonu\n" + email + " adresine gönderilen doğrulama kodu: " + kod);
            String girilenKod = JOptionPane.showInputDialog(this, "E-postana gelen 6 haneli kodu gir:");
            if (girilenKod == null || !girilenKod.trim().equals(String.valueOf(kod))) {
                JOptionPane.showMessageDialog(this, "Doğrulama kodu hatalı!");
                return;
            }
            String yeniSifre = JOptionPane.showInputDialog(this, "Yeni şifreni gir:");
            if (yeniSifre != null && !yeniSifre.trim().isEmpty()) {
                if (KullaniciDAO.sifreGuncelle(email, yeniSifre.trim())) {
                    JOptionPane.showMessageDialog(this, "Şifren başarıyla yenilendi! Yeni şifrenle giriş yapabilirsin.");
                }
            }
        });

        add(anaPanel);
    }
}