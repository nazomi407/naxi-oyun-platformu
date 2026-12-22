package com.naxi.games;

import com.naxi.dao.OyunDAO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.*;

public class CymaxOyunu extends JFrame {
    public CymaxOyunu(String oyunAdi) {
        this(oyunAdi, -1);
    }

    public CymaxOyunu(String oyunAdi, int kullaniciId) {
        setTitle(oyunAdi + " - Ev Soygunu & Matrix Hack");
        setSize(880, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        add(new OyunAlani(oyunAdi, kullaniciId));
    }

    private static class Obje {
        int x, y, w = 46, h = 46;
        String tur; // "SANDIK", "TERMINAL", "SILAH", "KART"
        boolean acildi = false;
        Obje(int x, int y, String tur) { this.x = x; this.y = y; this.tur = tur; }
        Rectangle rect() { return new Rectangle(x, y, w, h); }
    }

    private static class Drone {
        int x, y, dx, dy;
        Drone(int x, int y, int dx, int dy) { this.x = x; this.y = y; this.dx = dx; this.dy = dy; }
        Rectangle rect() { return new Rectangle(x, y, 42, 42); }
    }

    private static class Lazer {
        int x, y, dx, dy;
        Lazer(int x, int y, int dx, int dy) { this.x = x; this.y = y; this.dx = dx; this.dy = dy; }
    }

    private static class LazerTuzagi {
        Rectangle alan;
        boolean aktif = true;
        LazerTuzagi(int x, int y, int w, int h) { alan = new Rectangle(x, y, w, h); }
    }

    // Yukarıdan akan harflerle kelime bulma (Hack Mini Oyunu)
    private static class HackPenceresi extends JDialog {
        private boolean basarili = false;
        private String hedefKelime;
        private String ipucu;
        private int bulunanIndex = 0;
        private int kalanSaniye = 22;
        private List<AkanHarf> harfler = new ArrayList<>();
        private Random rnd = new Random();
        private Timer animTimer, sureTimer;

        private static class AkanHarf {
            char c;
            int x, y, hiz;
            AkanHarf(char c, int x, int y, int hiz) { this.c = c; this.x = x; this.y = y; this.hiz = hiz; }
            Rectangle rect() { return new Rectangle(x - 14, y - 22, 32, 30); }
        }

        HackPenceresi(Component parent) {
            super(SwingUtilities.getWindowAncestor(parent), "SİBER TERMİNAL HACK", ModalityType.APPLICATION_MODAL);
            setSize(480, 420);
            setLocationRelativeTo(parent);
            setResizable(false);

            String[][] sorular = {
                {"NAXI", "İpucu: İçinde bulunduğumuz oyun platformunun adı (4 harf)"},
                {"KASA", "İpucu: Paraların ve değerli eşyaların saklandığı yer (4 harf)"},
                {"LAZER", "İpucu: Siber silahın ateşlediği ışın (5 harf)"},
                {"DRONE", "İpucu: Odada devriye gezen uçan güvenlik robotu (5 harf)"},
                {"CYMAX", "İpucu: Bu siber soygun oyununun adı (5 harf)"},
                {"KOD", "İpucu: Bilgisayarların anladığı yazılım satırları (3 harf)"},
                {"VERI", "İpucu: Bilgisayarlardan çaldığımız dijital bilgiler (4 harf)"}
            };
            String[] secilen = sorular[rnd.nextInt(sorular.length)];
            hedefKelime = secilen[0];
            ipucu = secilen[1];

            JPanel tuval = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Üst İpucu ve Kelime Kutusu
                    g2.setColor(new Color(15, 23, 42));
                    g2.fillRect(0, 0, getWidth(), 95);
                    g2.setColor(new Color(103, 232, 249));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    g2.drawString(ipucu, 15, 25);

                    g2.setColor(new Color(244, 114, 182));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    g2.drawString("Süre: " + kalanSaniye + " sn  |  Akan doğru harflere TIKLA veya KLAVYEDEN yaz!", 15, 48);

                    StringBuilder gosterim = new StringBuilder();
                    for (int i = 0; i < hedefKelime.length(); i++) {
                        gosterim.append(i < bulunanIndex ? hedefKelime.charAt(i) : "_").append("  ");
                    }
                    g2.setColor(new Color(16, 185, 129));
                    g2.setFont(new Font("Consolas", Font.BOLD, 26));
                    g2.drawString(gosterim.toString(), 20, 82);

                    // Akan harfler
                    g2.setFont(new Font("Consolas", Font.BOLD, 22));
                    for (AkanHarf h : harfler) {
                        boolean siradakiMi = (bulunanIndex < hedefKelime.length() && h.c == hedefKelime.charAt(bulunanIndex));
                        g2.setColor(siradakiMi ? new Color(16, 185, 129) : new Color(6, 182, 212));
                        g2.drawString(String.valueOf(h.c), h.x, h.y);
                    }
                }
            };
            tuval.setBackground(new Color(9, 13, 22));
            tuval.setFocusable(true);

            tuval.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (bulunanIndex >= hedefKelime.length()) return;
                    char aranan = hedefKelime.charAt(bulunanIndex);
                    for (int i = 0; i < harfler.size(); i++) {
                        AkanHarf h = harfler.get(i);
                        if (h.rect().contains(e.getPoint()) && h.c == aranan) {
                            harfler.remove(i);
                            bulunanIndex++;
                            if (bulunanIndex == hedefKelime.length()) basariylaBitir();
                            break;
                        }
                    }
                    tuval.repaint();
                }
            });

            tuval.addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    if (bulunanIndex >= hedefKelime.length()) return;
                    char basilan = Character.toUpperCase(e.getKeyChar());
                    if (basilan == hedefKelime.charAt(bulunanIndex)) {
                        bulunanIndex++;
                        if (bulunanIndex == hedefKelime.length()) basariylaBitir();
                        tuval.repaint();
                    }
                }
            });

            animTimer = new Timer(35, e -> {
                if (rnd.nextInt(100) < 35) {
                    char rastgele = (rnd.nextInt(100) < 42 && bulunanIndex < hedefKelime.length())
                        ? hedefKelime.charAt(bulunanIndex)
                        : (char) ('A' + rnd.nextInt(26));
                    harfler.add(new AkanHarf(rastgele, 25 + rnd.nextInt(410), 105, 2 + rnd.nextInt(3)));
                }
                for (AkanHarf h : harfler) h.y += h.hiz;
                harfler.removeIf(h -> h.y > 410);
                tuval.repaint();
            });

            sureTimer = new Timer(1000, e -> {
                kalanSaniye--;
                if (kalanSaniye <= 0) {
                    animTimer.stop();
                    sureTimer.stop();
                    dispose();
                }
                tuval.repaint();
            });

            animTimer.start();
            sureTimer.start();
            add(tuval);
        }

        private void basariylaBitir() {
            basarili = true;
            animTimer.stop();
            sureTimer.stop();
            JOptionPane.showMessageDialog(this, "SİSTEM HACKLENDİ! (" + hedefKelime + ")");
            dispose();
        }

        boolean isBasarili() { return basarili; }
    }

    private static class OyunAlani extends JPanel implements ActionListener, KeyListener {
        private BufferedImage karakterImg, sandikImg, terminalImg, silahImg, droneImg;
        private String oyunAdi;
        private int kullaniciId;
        private int px = 55, py = 270, bakisX = 1, bakisY = 0;
        private int seviye = 1, skor = 0, can = 4;
        private boolean silahVar = false, kartVar = false;
        private boolean bitti = false, kazandi = false;
        private int hasarBekleme = 0, lazerSayac = 0;
        private String mesaj = "";

        private boolean yukari, asagi, sol, sag;
        private List<Obje> objeler = new ArrayList<>();
        private List<Drone> dronelar = new ArrayList<>();
        private List<Lazer> lazerler = new ArrayList<>();
        private List<LazerTuzagi> tuzaklar = new ArrayList<>();
        private List<Rectangle> duvarlar = new ArrayList<>();
        private Rectangle kasaKapisi;
        private Rectangle cikisKapisi = new Rectangle(795, 250, 38, 85);
        private Timer timer = new Timer(22, this);

        OyunAlani(String oyunAdi, int kullaniciId) {
            this.oyunAdi = oyunAdi;
            this.kullaniciId = kullaniciId;
            setBackground(new Color(18, 20, 34));
            setFocusable(true);
            addKeyListener(this);

            karakterImg = spriteYukle("cymax_karakter");
            sandikImg = spriteYukle("cymax_sandik");
            terminalImg = spriteYukle("cymax_terminal");
            silahImg = spriteYukle("cymax_silah");
            droneImg = spriteYukle("cymax_drone");

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    etkilesimYap(e.getPoint());
                }
            });

            seviyeKur(1);
            timer.start();
        }

        private BufferedImage spriteYukle(String ad) {
            String[] yollar = {"images/oyun_cizimleri/" + ad + ".png", "images/oyun_cizimleri/" + ad + ".jpg", "images/oyun_cizimleri/" + ad + ".jpeg"};
            for (String yol : yollar) {
                File f = new File(yol);
                if (f.exists()) {
                    try {
                        BufferedImage ham = ImageIO.read(f);
                        BufferedImage seffaf = new BufferedImage(ham.getWidth(), ham.getHeight(), BufferedImage.TYPE_INT_ARGB);
                        for (int y = 0; y < ham.getHeight(); y++) {
                            for (int x = 0; x < ham.getWidth(); x++) {
                                int rgb = ham.getRGB(x, y);
                                Color c = new Color(rgb, true);
                                seffaf.setRGB(x, y, (c.getRed() > 232 && c.getGreen() > 232 && c.getBlue() > 232) ? 0x00000000 : rgb);
                            }
                        }
                        return seffaf;
                    } catch (Exception ignored) {}
                }
            }
            return null;
        }

        private void seviyeKur(int s) {
            this.seviye = s;
            px = 55; py = 270;
            kartVar = false;
            objeler.clear(); dronelar.clear(); lazerler.clear(); duvarlar.clear(); tuzaklar.clear();

            // Çok odalı karmaşık bina planı (Koridorlar ve Odalar)
            duvarlar.add(new Rectangle(210, 55, 20, 175));
            duvarlar.add(new Rectangle(210, 320, 20, 215));
            duvarlar.add(new Rectangle(430, 55, 20, 120));
            duvarlar.add(new Rectangle(430, 260, 20, 140));
            duvarlar.add(new Rectangle(230, 260, 120, 20));
            duvarlar.add(new Rectangle(620, 55, 20, 190));
            duvarlar.add(new Rectangle(620, 340, 20, 195));

            // Kasa Odasını ayıran kilitli iç kapı (Güvenlik Kartı gerektirir!)
            kasaKapisi = new Rectangle(620, 245, 20, 95);

            if (s == 1) {
                objeler.add(new Obje(110, 95, "SILAH"));
                objeler.add(new Obje(110, 440, "KART"));
                objeler.add(new Obje(300, 100, "SANDIK"));
                objeler.add(new Obje(710, 110, "TERMINAL"));
                dronelar.add(new Drone(330, 360, 0, 3));
                tuzaklar.add(new LazerTuzagi(450, 210, 165, 8));
                mesaj = "Ev 1/5: Neon Apartman — Silahı ve Kartı bul, iç kapıyı aç, terminali hackle!";
            } else if (s == 2) {
                objeler.add(new Obje(310, 440, "KART"));
                objeler.add(new Obje(100, 100, "SANDIK"));
                objeler.add(new Obje(510, 95, "SANDIK"));
                objeler.add(new Obje(700, 440, "TERMINAL"));
                dronelar.add(new Drone(280, 160, 3, 0));
                dronelar.add(new Drone(520, 280, 0, 4));
                tuzaklar.add(new LazerTuzagi(230, 295, 195, 8));
                mesaj = "Ev 2/5: Siber Banka — Lazer tuzaklarına dikkat et!";
            } else if (s == 3) {
                objeler.add(new Obje(500, 450, "KART"));
                objeler.add(new Obje(290, 95, "TERMINAL"));
                objeler.add(new Obje(710, 95, "TERMINAL"));
                objeler.add(new Obje(100, 450, "SANDIK"));
                dronelar.add(new Drone(270, 350, 4, 0));
                dronelar.add(new Drone(520, 180, 0, 4));
                dronelar.add(new Drone(700, 260, 0, 3));
                tuzaklar.add(new LazerTuzagi(450, 195, 165, 8));
                mesaj = "Ev 3/5: Veri Merkezi — İki terminali de hacklemen gerek!";
            } else if (s == 4) {
                objeler.add(new Obje(100, 95, "KART"));
                objeler.add(new Obje(320, 440, "SANDIK"));
                objeler.add(new Obje(510, 100, "TERMINAL"));
                objeler.add(new Obje(710, 440, "TERMINAL"));
                dronelar.add(new Drone(260, 200, 4, 2));
                dronelar.add(new Drone(500, 300, -4, 3));
                dronelar.add(new Drone(700, 150, 0, 5));
                tuzaklar.add(new LazerTuzagi(230, 140, 195, 8));
                tuzaklar.add(new LazerTuzagi(450, 405, 165, 8));
                mesaj = "Ev 4/5: Yüksek Güvenlikli Laboratuvar — Dronelar çok hızlı!";
            } else {
                objeler.add(new Obje(520, 100, "KART"));
                objeler.add(new Obje(100, 450, "SANDIK"));
                objeler.add(new Obje(300, 95, "TERMINAL"));
                objeler.add(new Obje(710, 100, "TERMINAL"));
                objeler.add(new Obje(710, 450, "TERMINAL"));
                dronelar.add(new Drone(260, 150, 5, 0));
                dronelar.add(new Drone(280, 400, 4, 2));
                dronelar.add(new Drone(510, 250, 0, 5));
                dronelar.add(new Drone(700, 280, -3, 4));
                tuzaklar.add(new LazerTuzagi(450, 220, 165, 8));
                tuzaklar.add(new LazerTuzagi(230, 350, 195, 8));
                mesaj = "Ev 5/5: FİNAL MEGA KASA — 3 Terminali hackle ve büyük soygunu bitir!";
            }
        }

        private boolean kapiAcikMi() {
            for (Obje o : objeler) if (o.tur.equals("TERMINAL") && !o.acildi) return false;
            return true;
        }

        private void etkilesimYap(Point tik) {
            if (bitti || kazandi) return;
            Rectangle oyuncuAlan = new Rectangle(px - 38, py - 38, 130, 130);
            for (Obje o : objeler) {
                if (o.acildi) continue;
                boolean yakin = oyuncuAlan.intersects(o.rect());
                boolean tiklandi = tik != null && o.rect().contains(tik);
                if (yakin && (tik == null || tiklandi)) {
                    if (o.tur.equals("SILAH")) {
                        o.acildi = true; silahVar = true; skor += 50;
                        mesaj = "Siber Silah alındı! SPACE ile lazer ateşleyebilirsin.";
                    } else if (o.tur.equals("KART")) {
                        o.acildi = true; kartVar = true; skor += 100;
                        mesaj = "Güvenlik Kartı alındı! Sağdaki Kasa Odası kapısı açıldı!";
                    } else if (o.tur.equals("SANDIK")) {
                        o.acildi = true; skor += 200;
                        mesaj = "Sandık soyuldu! +200 Siber Kredi!";
                    } else if (o.tur.equals("TERMINAL")) {
                        yukari = asagi = sol = sag = false;
                        HackPenceresi hp = new HackPenceresi(this);
                        hp.setVisible(true);
                        if (hp.isBasarili()) {
                            o.acildi = true; skor += 350;
                            mesaj = kapiAcikMi() ? "Tüm terminaller hacklendi! Yeşil ÇIKIŞ kapısından geç!" : "Terminal hacklendi! (+350)";
                        } else {
                            mesaj = "Hack süresi doldu! Tekrar dene.";
                        }
                    }
                    break;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            g2.setColor(new Color(12, 14, 24));
            g2.fillRect(0, 0, getWidth(), 48);
            g2.setColor(new Color(103, 232, 249));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(String.format("Ev: %d/5  |  Skor: %d  |  Can: %s  |  Kart: %s  |  Silah: %s",
                seviye, skor, "❤".repeat(Math.max(0, can)), kartVar ? "VAR" : "YOK", silahVar ? "VAR (SPACE)" : "YOK"), 15, 22);
            g2.setColor(new Color(244, 114, 182));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(mesaj, 15, 40);

            // Zemin
            g2.setColor(new Color(28, 32, 50));
            g2.fillRect(25, 55, 810, 480);
            g2.setColor(new Color(40, 45, 70));
            for (int x = 25; x < 835; x += 40) g2.drawLine(x, 55, x, 535);
            for (int y = 55; y < 535; y += 40) g2.drawLine(25, y, 835, y);

            // Duvarlar
            g2.setColor(new Color(6, 182, 212));
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(25, 55, 810, 480);
            for (Rectangle d : duvarlar) {
                g2.setColor(new Color(71, 85, 105));
                g2.fillRect(d.x, d.y, d.width, d.height);
                g2.setColor(new Color(244, 114, 182));
                g2.drawRect(d.x, d.y, d.width, d.height);
            }

            // Kilitli İç Kasa Kapısı
            if (!kartVar) {
                g2.setColor(new Color(234, 88, 12));
                g2.fillRect(kasaKapisi.x, kasaKapisi.y, kasaKapisi.width, kasaKapisi.height);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString("KART", kasaKapisi.x - 4, kasaKapisi.y + 50);
            }

            // Lazer Tuzakları
            for (LazerTuzagi lt : tuzaklar) {
                if (lt.aktif) {
                    g2.setColor(new Color(239, 68, 68));
                    g2.fillRect(lt.alan.x, lt.alan.y, lt.alan.width, lt.alan.height);
                } else {
                    g2.setColor(new Color(100, 116, 139, 90));
                    g2.drawRect(lt.alan.x, lt.alan.y, lt.alan.width, lt.alan.height);
                }
            }

            // Çıkış kapısı
            g2.setColor(kapiAcikMi() ? new Color(16, 185, 129) : new Color(185, 28, 28));
            g2.fillRect(cikisKapisi.x, cikisKapisi.y, cikisKapisi.width, cikisKapisi.height);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString(kapiAcikMi() ? "ÇIKIŞ" : "KİLİTLİ", cikisKapisi.x + 2, cikisKapisi.y + 48);

            // Objeler
            for (Obje o : objeler) {
                if (o.acildi) continue;
                if (o.tur.equals("KART")) {
                    g2.setColor(new Color(251, 146, 60));
                    g2.fillRoundRect(o.x + 6, o.y + 12, 34, 24, 6, 6);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.drawString("KART", o.x + 9, o.y + 28);
                } else {
                    BufferedImage img = o.tur.equals("SANDIK") ? sandikImg : o.tur.equals("TERMINAL") ? terminalImg : silahImg;
                    if (img != null) g2.drawImage(img, o.x, o.y, o.w, o.h, null);
                }
            }

            g2.setColor(new Color(103, 232, 249));
            for (Lazer l : lazerler) g2.fillOval(l.x, l.y, 10, 10);

            for (Drone dr : dronelar) {
                if (droneImg != null) g2.drawImage(droneImg, dr.x, dr.y, 42, 42, null);
            }

            if (hasarBekleme % 4 == 0 && karakterImg != null) {
                g2.drawImage(karakterImg, px, py, 50, 50, null);
            }

            if (bitti || kazandi) {
                g2.setColor(new Color(0, 0, 0, 185));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(kazandi ? new Color(16, 185, 129) : new Color(244, 114, 140));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                g2.drawString(kazandi ? "EFSANE! TÜM 5 EVİ DE SOYDUN!" : "YAKALANDIN! OYUN BİTTİ", 185, 260);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("Skor: " + skor + "   |   Tekrar oynamak için R tuşuna bas", 240, 300);
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (bitti || kazandi) return;
            if (hasarBekleme > 0) hasarBekleme--;
            lazerSayac++;
            if (lazerSayac % 65 == 0) {
                for (LazerTuzagi lt : tuzaklar) lt.aktif = !lt.aktif;
            }

            int hiz = 5;
            int nx = px + (sag ? hiz : 0) - (sol ? hiz : 0);
            int ny = py + (asagi ? hiz : 0) - (yukari ? hiz : 0);
            if (nx > 28 && nx < 782 && !duvaraCarptiMi(nx, py)) px = nx;
            if (ny > 58 && ny < 480 && !duvaraCarptiMi(px, ny)) py = ny;

            Iterator<Lazer> itL = lazerler.iterator();
            while (itL.hasNext()) {
                Lazer l = itL.next();
                l.x += l.dx; l.y += l.dy;
                if (l.x < 25 || l.x > 835 || l.y < 55 || l.y > 535 || duvaraCarptiMi(l.x - 20, l.y - 20)) {
                    itL.remove(); continue;
                }
                Iterator<Drone> itD = dronelar.iterator();
                while (itD.hasNext()) {
                    Drone dr = itD.next();
                    if (dr.rect().contains(l.x, l.y)) {
                        itD.remove(); itL.remove(); skor += 100;
                        mesaj = "Drone imha edildi! (+100)";
                        break;
                    }
                }
            }

            Rectangle oyuncuRect = new Rectangle(px + 8, py + 8, 34, 34);
            for (LazerTuzagi lt : tuzaklar) {
                if (lt.aktif && oyuncuRect.intersects(lt.alan) && hasarBekleme == 0) {
                    can--; hasarBekleme = 45;
                    if (can <= 0) {
                        bitti = true;
                        OyunDAO.skorKaydet(kullaniciId, oyunAdi, skor);
                    }
                }
            }

            for (Drone dr : dronelar) {
                dr.x += dr.dx; dr.y += dr.dy;
                if (dr.x < 32 || dr.x > 785 || duvaraCarptiMi(dr.x, dr.y)) dr.dx = -dr.dx;
                if (dr.y < 60 || dr.y > 480 || duvaraCarptiMi(dr.x, dr.y)) dr.dy = -dr.dy;
                if (oyuncuRect.intersects(dr.rect()) && hasarBekleme == 0) {
                    can--; hasarBekleme = 45;
                    if (can <= 0) {
                        bitti = true;
                        OyunDAO.skorKaydet(kullaniciId, oyunAdi, skor);
                    }
                }
            }

            if (kapiAcikMi() && oyuncuRect.intersects(cikisKapisi)) {
                if (seviye < 5) seviyeKur(seviye + 1);
                else {
                    kazandi = true;
                    OyunDAO.skorKaydet(kullaniciId, oyunAdi, skor);
                }
            }
            repaint();
        }

        private boolean duvaraCarptiMi(int x, int y) {
            Rectangle r = new Rectangle(x + 6, y + 6, 38, 38);
            for (Rectangle d : duvarlar) if (r.intersects(d)) return true;
            if (!kartVar && r.intersects(kasaKapisi)) return true;
            return false;
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();
            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) { yukari = true; bakisX = 0; bakisY = -1; }
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) { asagi = true; bakisX = 0; bakisY = 1; }
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) { sol = true; bakisX = -1; bakisY = 0; }
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) { sag = true; bakisX = 1; bakisY = 0; }
            if (k == KeyEvent.VK_E) etkilesimYap(null);
            if (k == KeyEvent.VK_SPACE && silahVar && !bitti && !kazandi) {
                lazerler.add(new Lazer(px + 22, py + 22, bakisX * 11, bakisY * 11));
            }
            if (k == KeyEvent.VK_R && (bitti || kazandi)) {
                skor = 0; can = 4; silahVar = false; bitti = false; kazandi = false;
                seviyeKur(1);
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int k = e.getKeyCode();
            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) yukari = false;
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) asagi = false;
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) sol = false;
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) sag = false;
        }
        @Override public void keyTyped(KeyEvent e) {}
    }
}
