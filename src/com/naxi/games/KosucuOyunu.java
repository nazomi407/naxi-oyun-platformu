package com.naxi.games;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class KosucuOyunu extends JFrame {
    public KosucuOyunu(String oyunAdi) {
        setTitle(oyunAdi + " - Naxi 2D");
        setSize(640, 360);
        setLocationRelativeTo(null);
        setResizable(false);
        add(new OyunAlani());
    }

    private static class OyunAlani extends JPanel implements ActionListener, KeyListener {
        private int oyuncuY = 230, hizY = 0;
        private boolean zipladi = false;
        private int skor = 0;
        private boolean bitti = false;
        private List<Integer> engeller = new ArrayList<>();
        private Random rnd = new Random();
        private Timer timer = new Timer(20, this);

        OyunAlani() {
            setBackground(new Color(255, 245, 247));
            setFocusable(true);
            addKeyListener(this);
            engeller.add(640);
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Zemin
            g2.setColor(new Color(251, 146, 60));
            g2.fillRect(0, 270, getWidth(), 90);

            // Oyuncu (Toz pembe karakter)
            g2.setColor(new Color(244, 114, 140));
            g2.fillRoundRect(80, oyuncuY, 36, 40, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillOval(102, oyuncuY + 8, 8, 8);

            // Engeller
            g2.setColor(new Color(55, 42, 48));
            for (int ex : engeller) {
                g2.fillRoundRect(ex, 235, 24, 35, 6, 6);
            }

            g2.setColor(new Color(55, 42, 48));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Skor: " + skor + "   (Zıplamak için SPACE veya ↑)", 20, 30);

            if (bitti) {
                g2.setColor(new Color(234, 88, 12));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                g2.drawString("Oyun Bitti! Tekrar için R'ye bas", 145, 150);
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (bitti) return;
            oyuncuY += hizY;
            hizY += 1;
            if (oyuncuY >= 230) {
                oyuncuY = 230;
                hizY = 0;
                zipladi = false;
            }

            for (int i = 0; i < engeller.size(); i++) {
                int nx = engeller.get(i) - 6;
                engeller.set(i, nx);
                if (new Rectangle(80, oyuncuY, 36, 40).intersects(new Rectangle(nx, 235, 24, 35))) {
                    bitti = true;
                }
            }
            if (!engeller.isEmpty() && engeller.get(0) < -30) {
                engeller.remove(0);
                skor += 10;
            }
            if (engeller.isEmpty() || engeller.get(engeller.size() - 1) < 380 + rnd.nextInt(140)) {
                if (engeller.size() < 3) engeller.add(660 + rnd.nextInt(150));
            }
            repaint();
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if ((e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_UP) && !zipladi && !bitti) {
                hizY = -15;
                zipladi = true;
            }
            if (e.getKeyCode() == KeyEvent.VK_R && bitti) {
                engeller.clear();
                engeller.add(640);
                skor = 0;
                bitti = false;
            }
        }
        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}
    }
}
