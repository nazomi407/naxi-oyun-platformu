package com.naxi.games;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class HafizaLabirentOyunu extends JFrame {
    public HafizaLabirentOyunu(String oyunAdi) {
        setTitle(oyunAdi + " - Naxi 2D");
        setSize(460, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        add(new OyunAlani());
    }

    private static class OyunAlani extends JPanel implements KeyListener {
        private int[][] harita = {
            {1,1,1,1,1,1,1,1,1,1},
            {1,0,0,2,1,0,0,0,2,1},
            {1,0,1,0,1,0,1,1,0,1},
            {1,0,1,0,0,0,0,1,0,1},
            {1,2,1,1,1,1,0,1,0,1},
            {1,0,0,0,2,1,0,0,0,1},
            {1,1,1,0,1,1,1,1,0,1},
            {1,2,0,0,0,0,2,1,0,1},
            {1,0,1,1,1,0,0,0,3,1},
            {1,1,1,1,1,1,1,1,1,1}
        };
        private int px = 1, py = 1, kalanKristal = 6;
        private boolean kazandi = false;

        OyunAlani() {
            setBackground(new Color(255, 245, 247));
            setFocusable(true);
            addKeyListener(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int b = 42;
            for (int r = 0; r < 10; r++) {
                for (int c = 0; c < 10; c++) {
                    int x = 15 + c * b, y = 35 + r * b;
                    if (harita[r][c] == 1) {
                        g2.setColor(new Color(244, 114, 140));
                        g2.fillRoundRect(x, y, b - 2, b - 2, 8, 8);
                    } else if (harita[r][c] == 2) {
                        g2.setColor(new Color(251, 146, 60));
                        g2.fillOval(x + 10, y + 10, 20, 20);
                    } else if (harita[r][c] == 3) {
                        g2.setColor(kalanKristal == 0 ? new Color(16, 185, 129) : Color.LIGHT_GRAY);
                        g2.fillRoundRect(x + 6, y + 6, b - 14, b - 14, 8, 8);
                    }
                }
            }
            // Oyuncu
            g2.setColor(new Color(55, 42, 48));
            g2.fillOval(15 + px * b + 7, 35 + py * b + 7, 26, 26);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(kazandi ? "Tebrikler, Labirenti Çözdün!" : "Kalan Kristal: " + kalanKristal + " (Ok tuşlarıyla oyna)", 20, 22);
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (kazandi) return;
            int nx = px, ny = py;
            if (e.getKeyCode() == KeyEvent.VK_UP) ny--;
            if (e.getKeyCode() == KeyEvent.VK_DOWN) ny++;
            if (e.getKeyCode() == KeyEvent.VK_LEFT) nx--;
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) nx++;

            if (harita[ny][nx] != 1) {
                px = nx; py = ny;
                if (harita[py][px] == 2) {
                    harita[py][px] = 0;
                    kalanKristal--;
                }
                if (harita[py][px] == 3 && kalanKristal == 0) {
                    kazandi = true;
                }
            }
            repaint();
        }
        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}
    }
}
