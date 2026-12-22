package com.naxi.games;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class UzaySavunmaOyunu extends JFrame {
    public UzaySavunmaOyunu(String oyunAdi) {
        setTitle(oyunAdi + " - Naxi 2D");
        setSize(520, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        add(new OyunAlani());
    }

    private static class OyunAlani extends JPanel implements ActionListener, KeyListener {
        private int gemiX = 235;
        private int skor = 0;
        private boolean bitti = false;
        private List<Point> mermiler = new ArrayList<>();
        private List<Point> meteorlar = new ArrayList<>();
        private Random rnd = new Random();
        private int sayac = 0;
        private Timer timer = new Timer(25, this);

        OyunAlani() {
            setBackground(new Color(28, 25, 42));
            setFocusable(true);
            addKeyListener(this);
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Gemi
            g2.setColor(new Color(244, 114, 140));
            g2.fillPolygon(new int[]{gemiX + 20, gemiX, gemiX + 40}, new int[]{460, 500, 500}, 3);

            // Mermiler
            g2.setColor(new Color(251, 146, 60));
            for (Point m : mermiler) g2.fillRect(m.x, m.y, 5, 14);

            // Meteorlar
            g2.setColor(new Color(148, 163, 184));
            for (Point met : meteorlar) g2.fillOval(met.x, met.y, 32, 32);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Skor: " + skor + "  |  ← → Hareket, SPACE Ateş", 15, 25);

            if (bitti) {
                g2.setColor(new Color(251, 146, 60));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                g2.drawString("Oyun Bitti! Tekrar için R", 115, 260);
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (bitti) return;
            sayac++;
            if (sayac % 22 == 0) meteorlar.add(new Point(rnd.nextInt(460), -30));

            for (Point m : mermiler) m.y -= 10;
            mermiler.removeIf(m -> m.y < 0);

            for (Point met : meteorlar) {
                met.y += 3;
                if (met.y > 460 && Math.abs(met.x - gemiX) < 35) bitti = true;
            }
            meteorlar.removeIf(met -> met.y > 560);

            Iterator<Point> itMet = meteorlar.iterator();
            while (itMet.hasNext()) {
                Point met = itMet.next();
                Rectangle rMet = new Rectangle(met.x, met.y, 32, 32);
                Iterator<Point> itMer = mermiler.iterator();
                while (itMer.hasNext()) {
                    Point mer = itMer.next();
                    if (rMet.intersects(new Rectangle(mer.x, mer.y, 5, 14))) {
                        itMer.remove();
                        itMet.remove();
                        skor += 15;
                        break;
                    }
                }
            }
            repaint();
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT && gemiX > 10) gemiX -= 18;
            if (e.getKeyCode() == KeyEvent.VK_RIGHT && gemiX < 460) gemiX += 18;
            if (e.getKeyCode() == KeyEvent.VK_SPACE && !bitti) mermiler.add(new Point(gemiX + 18, 455));
            if (e.getKeyCode() == KeyEvent.VK_R && bitti) {
                meteorlar.clear(); mermiler.clear(); skor = 0; bitti = false;
            }
        }
        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}
    }
}
