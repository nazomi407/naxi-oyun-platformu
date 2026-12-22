package com.naxi.ui;

import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Tema {
    
    public static final Color ARKA_PLAN = new Color(255, 245, 247);
    public static final Color KART_ARKA_PLAN = new Color(255, 255, 255);
    public static final Color MENU_ARKA_PLAN = new Color(255, 228, 235);
    public static final Color TURKUAZ = new Color(244, 114, 140);
    public static final Color TURKUAZ_KOYU = new Color(251, 146, 60);
    public static final Color TURKUAZ_ACIK = new Color(234, 88, 12);
    public static final Color YAZI_BEYAZ = new Color(55, 42, 48);
    public static final Color YAZI_GRI = new Color(130, 110, 120);
    public static final Color INDIRIM_YESIL = new Color(234, 88, 12);

    public static JButton turkuazButon(String metin) {
        JButton btn = new JButton(metin);
        btn.setBackground(TURKUAZ);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton koyuButon(String metin) {
        JButton btn = new JButton(metin);
        btn.setBackground(new Color(255, 237, 213));
        btn.setForeground(new Color(194, 65, 12));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TURKUAZ_KOYU, 1),
            new EmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JLabel etiket(String metin, int boyut, boolean kalin, Color renk) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(new Font("Segoe UI", kalin ? Font.BOLD : Font.PLAIN, boyut));
        lbl.setForeground(renk);
        return lbl;
    }


    public static ImageIcon resimYukle(String dosyaAdi, int genislik, int yukseklik) {
        if (dosyaAdi == null || dosyaAdi.isEmpty()) return null;
        String temelAd = dosyaAdi.contains(".") ? dosyaAdi.substring(0, dosyaAdi.lastIndexOf('.')) : dosyaAdi;
        String[] adaylar = {
            "images/" + dosyaAdi,
            "images/" + temelAd + ".jpg",
            "images/" + temelAd + ".jpeg",
            "images/" + temelAd + ".png",
            "../images/" + temelAd + ".jpg",
            "../images/" + temelAd + ".png"
        };
        for (String yol : adaylar) {
            File f = new File(yol);
            if (f.exists()) {
                ImageIcon ikon = new ImageIcon(f.getAbsolutePath());
                Image olcekli = ikon.getImage().getScaledInstance(genislik, yukseklik, Image.SCALE_SMOOTH);
                return new ImageIcon(olcekli);
            }
        }
        return null;
    }
}