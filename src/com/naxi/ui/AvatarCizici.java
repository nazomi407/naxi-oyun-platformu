package com.naxi.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

public class AvatarCizici {
    public static final String[] AVATARLAR = {"Siber", "Kedi", "Robot", "Tilki", "Astronot", "Kral"};

    public static ImageIcon avatarIkonu(String tur, int boyut) {
        if (tur == null) tur = "Siber";
        if (tur.equals("👑")) tur = "Kral";
        else if (tur.equals("🐱")) tur = "Kedi";
        else if (tur.equals("🚀")) tur = "Astronot";
        else if (tur.equals("🦊")) tur = "Tilki";

        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Daire Arka Plan
        Color arka = switch (tur) {
            case "Kedi" -> new Color(255, 214, 224);
            case "Robot" -> new Color(207, 250, 254);
            case "Tilki" -> new Color(255, 237, 213);
            case "Astronot" -> new Color(224, 231, 255);
            case "Kral" -> new Color(254, 243, 199);
            default -> new Color(253, 230, 238);
        };
        g.setColor(arka);
        g.fillOval(2, 2, 60, 60);
        g.setColor(Tema.TURKUAZ);
        g.setStroke(new BasicStroke(2.5f));
        g.drawOval(2, 2, 60, 60);

        switch (tur) {
            case "Kedi" -> {
                g.setColor(new Color(244, 114, 140));
                g.fillPolygon(new int[]{14, 20, 26}, new int[]{24, 10, 20}, 3);
                g.fillPolygon(new int[]{38, 44, 50}, new int[]{20, 10, 24}, 3);
                g.setColor(Color.WHITE);
                g.fillOval(14, 18, 36, 32);
                g.setColor(new Color(55, 42, 48));
                g.fillOval(22, 28, 5, 6);
                g.fillOval(37, 28, 5, 6);
                g.setColor(new Color(244, 114, 140));
                g.fillOval(29, 35, 6, 4);
                g.drawLine(16, 35, 23, 36); g.drawLine(41, 36, 48, 35);
            }
            case "Robot" -> {
                g.setColor(new Color(148, 163, 184));
                g.drawLine(32, 8, 32, 16);
                g.setColor(new Color(6, 182, 212));
                g.fillOval(29, 5, 6, 6);
                g.setColor(new Color(100, 116, 139));
                g.fillRoundRect(15, 16, 34, 32, 10, 10);
                g.setColor(new Color(15, 23, 42));
                g.fillRoundRect(19, 24, 26, 10, 5, 5);
                g.setColor(new Color(103, 232, 249));
                g.fillOval(23, 26, 6, 6);
                g.fillOval(35, 26, 6, 6);
                g.setColor(Color.WHITE);
                g.fillRect(25, 39, 14, 3);
            }
            case "Tilki" -> {
                g.setColor(new Color(234, 88, 12));
                g.fillPolygon(new int[]{14, 18, 28}, new int[]{24, 9, 20}, 3);
                g.fillPolygon(new int[]{36, 46, 50}, new int[]{20, 9, 24}, 3);
                g.fillOval(14, 18, 36, 32);
                g.setColor(Color.WHITE);
                g.fillOval(18, 32, 28, 18);
                g.setColor(new Color(55, 42, 48));
                g.fillOval(22, 28, 5, 5);
                g.fillOval(37, 28, 5, 5);
                g.fillOval(29, 37, 6, 5);
            }
            case "Astronot" -> {
                g.setColor(Color.WHITE);
                g.fillOval(12, 12, 40, 40);
                g.setColor(new Color(30, 41, 59));
                g.fillRoundRect(18, 20, 28, 20, 10, 10);
                g.setColor(new Color(103, 232, 249));
                g.fillOval(22, 24, 6, 4);
                g.setColor(new Color(251, 146, 60));
                g.fillRect(22, 48, 20, 6);
            }
            case "Kral" -> {
                g.setColor(new Color(245, 158, 11));
                g.fillPolygon(new int[]{18, 22, 28, 32, 36, 42, 46, 46, 18}, new int[]{22, 11, 18, 9, 18, 11, 22, 25, 25}, 9);
                g.setColor(new Color(255, 224, 189));
                g.fillOval(18, 23, 28, 26);
                g.setColor(new Color(55, 42, 48));
                g.fillOval(25, 32, 4, 5);
                g.fillOval(35, 32, 4, 5);
                g.drawArc(27, 37, 10, 6, 180, 180);
            }
            default -> { // Siber
                g.setColor(new Color(255, 224, 189));
                g.fillOval(17, 18, 30, 30);
                g.setColor(new Color(30, 41, 59));
                g.fillArc(16, 12, 32, 20, 0, 180);
                g.setColor(new Color(6, 182, 212));
                g.fillRoundRect(18, 26, 14, 9, 4, 4);
                g.setColor(new Color(244, 114, 182));
                g.fillRoundRect(32, 26, 14, 9, 4, 4);
            }
        }
        g.dispose();
        return new ImageIcon(img.getScaledInstance(boyut, boyut, Image.SCALE_SMOOTH));
    }
}
