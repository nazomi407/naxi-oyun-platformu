package com.naxi.games;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class YarisSporOyunu extends JFrame {
    public YarisSporOyunu(String oyunAdi) {
        setTitle(oyunAdi + " - Naxi 2D");
        setSize(420, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        add(new OyunAlani());
    }

    private static class OyunAlani extends JPanel implements ActionListener, KeyListener {
        private int serit = 1; // 0, 1, 2
        private int skor = 0;
        private boolean bitti = false;
        private List<Point> rakipler = new ArrayList<>();
        private Random rnd = new Random();
        private int sayac = 0;
        private Timer timer = new Timer(25, this);

        OyunAlani() {
            setBackground(new Color(55, 65, 81));
            setFocusable(true);
            addKeyListener(this);
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Şerit çizgileri
            g2.setColor(Color.WHITE);
            g2.fillRect(140, 0, 4, getHeight());
            g2.fillRect(275, 0, 4, getHeight());

            // Oyuncu arabası
            int x = 45 + serit * 135;
            g2.setColor(new Color(244, 114, 140));
            g2.fillRoundRect(x, 420, 50, 85, 14, 14);

            // Rakipler
            g2.setColor(new Color(251, 146, 60));
            for (Point r : rakipler) {
                g2.fillRoundRect(45 + r.x * 135, r.y, 50, 85, 14, 14);
            }

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Skor: " + skor + "  (← → Şerit Değiştir)", 15, 25);

            if (bitti) {
                g2.setColor(new Color(255, 237, 213));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                g2.drawString("Kaza! Tekrar için R'ye bas", 75, 260);
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (bitti) return;
            sayac++;
            if (sayac % 32 == 0) rakipler.add(new Point(rnd.nextInt(3), -90));
            for (Point r : rakipler) {
                r.y += 7;
                if (r.x == serit && r.y > 340 && r.y < 500) bitti = true;
            }
            if (!rakipler.isEmpty() && rakipler.get(0).y > 560) {
                rakipler.remove(0);
                skor += 10;
            }
            repaint();
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT && serit > 0) serit--;
            if (e.getKeyCode() == KeyEvent.VK_RIGHT && serit < 2) serit++;
            if (e.getKeyCode() == KeyEvent.VK_R && bitti) {
                rakipler.clear(); skor = 0; bitti = false;
            }
        }
        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}
    }
}
