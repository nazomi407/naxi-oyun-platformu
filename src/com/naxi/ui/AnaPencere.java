package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.dao.OyunDAO;
import com.naxi.model.Kullanici;
import com.naxi.model.SepetOgesi;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AnaPencere extends JFrame {
    private Kullanici aktifKullanici;
    private List<SepetOgesi> sepet;
    private JPanel icerikPaneli = new JPanel(new BorderLayout());
    private JLabel kullaniciEtiketi;
    private JLabel naxiParaEtiketi;
    private JButton sepetBtn;
    private JButton sohbetBtn;
    private int sonMesajSayisi;
    private Timer bildirimTimer;

    public AnaPencere(Kullanici kullanici) {
        this.aktifKullanici = kullanici;
        this.sepet = OyunDAO.sepetiGetir(kullanici.getId());

        setTitle("Naxi - Oyun Platformu");
        setSize(1140, 730);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Pencere kapanırken çevrimdışı yap
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (bildirimTimer != null) bildirimTimer.stop();
                KullaniciDAO.durumGuncelle(aktifKullanici.getId(), false);
            }
        });

        JPanel solMenu = new JPanel();
        solMenu.setPreferredSize(new Dimension(235, 0));
        solMenu.setBackground(Tema.MENU_ARKA_PLAN);
        solMenu.setLayout(new BoxLayout(solMenu, BoxLayout.Y_AXIS));
        solMenu.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel logo = Tema.etiket("NAXI", 28, true, Tema.TURKUAZ);
        kullaniciEtiketi = new JLabel(" " + kullanici.getKullaniciAdi(), AvatarCizici.avatarIkonu(kullanici.getAvatar(), 32), SwingConstants.LEFT);
        kullaniciEtiketi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        kullaniciEtiketi.setForeground(Tema.YAZI_BEYAZ);
        naxiParaEtiketi = Tema.etiket(String.format("Naxi Para: %.2f TL", kullanici.getNaxiPara()), 13, true, Tema.TURKUAZ_ACIK);

        solMenu.add(logo);
        solMenu.add(Box.createVerticalStrut(8));
        solMenu.add(kullaniciEtiketi);
        solMenu.add(Box.createVerticalStrut(4));
        solMenu.add(naxiParaEtiketi);
        solMenu.add(Box.createVerticalStrut(18));

        JButton vitrinBtn = menuButonu("❄ Kış Vitrini");
        JButton magazaBtn = menuButonu("Mağaza");
        JButton oyunlarimBtn = menuButonu("Oyunlarım");
        JButton istekBtn = menuButonu("İstek Listesi");
        JButton skorBtn = menuButonu("🏆 Skor Tablosu");
        JButton arkadasBtn = menuButonu("Arkadaşlarım");
        sohbetBtn = menuButonu("Sohbet");
        JButton hesabimBtn = menuButonu("Hesabım");
        JButton carkBtn = menuButonu("🎁 Günlük Çark");
        sepetBtn = menuButonu("Sepetim (" + sepet.size() + ")");

        vitrinBtn.addActionListener(e -> sayfaGoster(new KarsilamaPaneli(this)));
        magazaBtn.addActionListener(e -> sayfaGoster(new MagazaPaneli(this)));
        oyunlarimBtn.addActionListener(e -> sayfaGoster(new OyunlarimPaneli(this)));
        istekBtn.addActionListener(e -> sayfaGoster(new IstekListesiPaneli(this)));
        skorBtn.addActionListener(e -> sayfaGoster(new SkorTablosuPaneli()));
        arkadasBtn.addActionListener(e -> sayfaGoster(new ArkadaslarPaneli(this)));
        sohbetBtn.addActionListener(e -> {
            sohbetBtn.setText("Sohbet");
            sohbetBtn.setBackground(Tema.KART_ARKA_PLAN);
            sayfaGoster(new SohbetPaneli(this));
        });
        hesabimBtn.addActionListener(e -> sayfaGoster(new HesabimPaneli(this)));
        carkBtn.addActionListener(e -> new GunlukCarkPenceresi(this).setVisible(true));
        sepetBtn.addActionListener(e -> sayfaGoster(new SepetPaneli(this)));

        for (JButton b : new JButton[]{vitrinBtn, magazaBtn, oyunlarimBtn, istekBtn, skorBtn, arkadasBtn, sohbetBtn, hesabimBtn, carkBtn, sepetBtn}) {
            solMenu.add(b);
            solMenu.add(Box.createVerticalStrut(6));
        }

        if (kullanici.isAdmin()) {
            JButton adminBtn = menuButonu("👑 Admin Paneli");
            adminBtn.addActionListener(e -> sayfaGoster(new AdminPaneli(this)));
            solMenu.add(adminBtn);
            solMenu.add(Box.createVerticalStrut(6));
        }

        solMenu.add(Box.createVerticalGlue());
        JButton cikisBtn = Tema.koyuButon("Çıkış Yap");
        cikisBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cikisBtn.addActionListener(e -> {
            if (bildirimTimer != null) bildirimTimer.stop();
            KullaniciDAO.durumGuncelle(aktifKullanici.getId(), false);
            dispose();
            new GirisEkrani().setVisible(true);
        });
        solMenu.add(cikisBtn);

        icerikPaneli.setBackground(Tema.ARKA_PLAN);
        add(solMenu, BorderLayout.WEST);
        add(icerikPaneli, BorderLayout.CENTER);

        // Yeni mesaj bildirim kontrolü (3 saniyede bir)
        sonMesajSayisi = KullaniciDAO.toplamGelenMesajSayisi(aktifKullanici.getId());
        bildirimTimer = new Timer(3000, e -> {
            int yeniSayi = KullaniciDAO.toplamGelenMesajSayisi(aktifKullanici.getId());
            if (yeniSayi > sonMesajSayisi) {
                sonMesajSayisi = yeniSayi;
                sohbetBtn.setText("💬 Sohbet (Yeni!)");
                sohbetBtn.setBackground(new Color(255, 237, 213));
                Toolkit.getDefaultToolkit().beep();
            }
        });
        bildirimTimer.start();

        sayfaGoster(new KarsilamaPaneli(this));
    }

    private JButton menuButonu(String yazi) {
        JButton btn = new JButton(yazi);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(Tema.KART_ARKA_PLAN);
        btn.setForeground(Tema.YAZI_BEYAZ);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void sayfaGoster(JPanel yeniSayfa) {
        icerikPaneli.removeAll();
        icerikPaneli.add(yeniSayfa, BorderLayout.CENTER);
        icerikPaneli.revalidate();
        icerikPaneli.repaint();
    }

    public Kullanici getAktifKullanici() { return aktifKullanici; }
    public List<SepetOgesi> getSepet() { return sepet; }

    public void sepeteEkle(SepetOgesi oge) {
        for (SepetOgesi mevcut : sepet) {
            boolean ayniOyun = mevcut.getOyun().getId() == oge.getOyun().getId();
            boolean ayniHedef = (mevcut.getHediyeKisi() == null && oge.getHediyeKisi() == null) ||
                (mevcut.getHediyeKisi() != null && oge.getHediyeKisi() != null &&
                 mevcut.getHediyeKisi().getId() == oge.getHediyeKisi().getId());
            if (ayniOyun && ayniHedef) {
                JOptionPane.showMessageDialog(this, "Bu oyun zaten sepetinde!");
                return;
            }
        }
        Integer hediyeId = oge.isHediyeMi() ? oge.getHediyeKisi().getId() : null;
        OyunDAO.sepeteEkleDB(aktifKullanici.getId(), oge.getOyun().getId(), hediyeId);
        sepet.add(oge);
        sepetEtiketiGuncelle();
        JOptionPane.showMessageDialog(this, oge.getOyun().getAd() + " sepete eklendi!");
    }

    public void sepetEtiketiGuncelle() {
        sepetBtn.setText("Sepetim (" + sepet.size() + ")");
    }

    public void bakiyeYenile() {
        kullaniciEtiketi.setIcon(AvatarCizici.avatarIkonu(aktifKullanici.getAvatar(), 32));
        kullaniciEtiketi.setText(" " + aktifKullanici.getKullaniciAdi());
        naxiParaEtiketi.setText(String.format("Naxi Para: %.2f TL", aktifKullanici.getNaxiPara()));
    }
}
