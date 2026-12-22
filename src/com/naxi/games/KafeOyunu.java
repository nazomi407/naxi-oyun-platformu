package com.naxi.games;

import com.naxi.dao.OyunDAO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.sound.sampled.FloatControl;
import javax.swing.*;
import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.player.Player;

public class KafeOyunu extends JFrame {
    public KafeOyunu(String oyunAdi, int kullaniciId) {
        setTitle(oyunAdi + " - Naxi 2D Gerçek Kafe");
        setSize(880, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        KafeAlani alan = new KafeAlani(oyunAdi, kullaniciId);
        add(alan);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { alan.muzikDurdur(); }
            @Override public void windowClosed(WindowEvent e) { alan.muzikDurdur(); }
        });
    }

    // Canlı ses seviyesi ayarlayabilen JLayer ses aygıtı
    private static class SesliAudioDevice extends JavaSoundAudioDevice {
        private volatile float sesYuzde = 0.7f;

        void sesAyarla(float yuzde) {
            this.sesYuzde = Math.max(0.0f, Math.min(1.0f, yuzde));
        }

        @Override
        protected void writeImpl(short[] samples, int offs, int len) throws javazoom.jl.decoder.JavaLayerException {
            float carp = sesYuzde;
            short[] kopya = new short[len];
            for (int i = 0; i < len; i++) {
                kopya[i] = (short) (samples[offs + i] * carp);
            }
            super.writeImpl(kopya, 0, len);
        }
    }

    private static class Masa {
        int x, y, w = 110, h = 70;
        String siparis = null;      // null = boş masa
        int musteriTip = 0;         // 0 veya 1
        int sabir = 100;
        int yemeSuresi = 0;         // >0 ise müşteri servisini yiyor
        Masa(int x, int y) { this.x = x; this.y = y; }
        Rectangle rect() { return new Rectangle(x, y, w, h); }
        Rectangle etkilesimAlani() { return new Rectangle(x - 45, y - 45, w + 90, h + 90); }
    }

    private static class TezgahUrun {
        String ad;
        int x, y;
        TezgahUrun(String ad, int x, int y) { this.ad = ad; this.x = x; this.y = y; }
        Rectangle rect() { return new Rectangle(x - 8, y - 8, 56, 56); }
    }

    private static class KafeAlani extends JPanel implements ActionListener, KeyListener {
        private static final String[] URUNLER = {"Kahve", "Kurabiye", "Çikolata", "Cupcake", "Dondurma", "Boba"};
        private Map<String, BufferedImage> resimler = new HashMap<>();
        private BufferedImage baristaImg, radyoImg, musteri1Img, musteri2Img;

        private String oyunAdi;
        private int kullaniciId;
        private int px = 410, py = 240;
        private boolean yukari, asagi, sol, sag;
        private String eldekiUrun = null;
        private int skor = 0, can = 3, servisSayisi = 0, sayac = 0;
        private boolean bitti = false;
        private String mesaj = "WASD/Oklarla yürü | Tezgahta E/Tıkla: Sipariş Al | Masada E/Tıkla: Servis Et | Q: Eli Boşalt";

        private Masa[] masalar = {
            new Masa(150, 290), new Masa(600, 290),
            new Masa(150, 445), new Masa(600, 445)
        };
        private TezgahUrun[] tezgahUrunleri = new TezgahUrun[URUNLER.length];
        private Rectangle radyoAlani = new Rectangle(50, 120, 68, 62);
        private Rectangle oncekiBtnAlani = new Rectangle(575, 10, 36, 28);
        private Rectangle oynatDurdurAlani = new Rectangle(616, 10, 42, 28);
        private Rectangle sonrakiBtnAlani = new Rectangle(663, 10, 36, 28);
        private Rectangle sesAzaltAlani = new Rectangle(715, 10, 34, 28);
        private Rectangle sesArtirAlani = new Rectangle(820, 10, 34, 28);
        private boolean muzikAcik = false;
        private int sarkiIndex = 0;
        private float sesSeviyesi = 0.7f;
        private List<File> mp3Listesi;
        private Player mp3Player;
        private SesliAudioDevice sesAygıt;
        private Thread mp3Thread;
        private Random rnd = new Random();
        private Timer timer = new Timer(24, this);

        KafeAlani(String oyunAdi, int kullaniciId) {
            this.oyunAdi = oyunAdi;
            this.kullaniciId = kullaniciId;
            setBackground(new Color(245, 226, 200));
            setFocusable(true);
            addKeyListener(this);

            baristaImg = yukle("kafe_barista.png");
            radyoImg = yukle("kafe_radyo.png");
            musteri1Img = yukle("kafe_musteri1.png");
            musteri2Img = yukle("kafe_musteri2.png");

            resimler.put("Kahve", yukle("kafe_kahve.png"));
            resimler.put("Kurabiye", yukle("kafe_kurabiye.png"));
            resimler.put("Çikolata", yukle("kafe_cikolata.png"));
            resimler.put("Cupcake", yukle("kafe_cupcake.png"));
            resimler.put("Dondurma", yukle("kafe_dondurma.png"));
            resimler.put("Boba", yukle("kafe_boba.png"));

            for (int i = 0; i < URUNLER.length; i++) {
                tezgahUrunleri[i] = new TezgahUrun(URUNLER[i], 210 + i * 95, 132);
            }

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    etkilesim(e.getPoint());
                }
            });

            musteriOturt(0);
            musteriOturt(1);
            timer.start();
        }

        private BufferedImage yukle(String ad) {
            try {
                File f = new File("images/oyun_cizimleri/" + ad);
                if (f.exists()) return ImageIO.read(f);
            } catch (Exception ignored) {}
            return null;
        }

        private void musteriOturt(int i) {
            masalar[i].siparis = URUNLER[rnd.nextInt(URUNLER.length)];
            masalar[i].musteriTip = rnd.nextInt(2);
            masalar[i].sabir = 100;
            masalar[i].yemeSuresi = 0;
        }

        private void mp3ListesiniYukle() {
            if (mp3Listesi != null) return;
            File[] klasorler = {
                new File("C:\\Users\\nazli\\OneDrive\\Resimler\\Desktop\\müzikler"),
                new File("music")
            };
            for (File kl : klasorler) {
                if (kl.exists() && kl.isDirectory()) {
                    File[] dosyalar = kl.listFiles((d, n) -> n.toLowerCase().endsWith(".mp3"));
                    if (dosyalar != null && dosyalar.length > 0) {
                        mp3Listesi = Arrays.asList(dosyalar);
                        Collections.shuffle(mp3Listesi);
                        return;
                    }
                }
            }
        }

        private void radyoTetikle() {
            sarkiCal(1);
        }

        private void sarkiCal(int yon) {
            mp3ListesiniYukle();
            if (mp3Listesi == null || mp3Listesi.isEmpty()) {
                mesaj = "📻 Müzik klasöründe .mp3 bulunamadı.";
                return;
            }
            muzikDurdur();
            sarkiIndex = (sarkiIndex + yon + mp3Listesi.size()) % mp3Listesi.size();
            File sarki = mp3Listesi.get(sarkiIndex);
            String temizAd = sarki.getName().replaceAll("(?i)\\.mp3$", "");
            muzikAcik = true;
            mesaj = "📻 Çalıyor: " + temizAd + "  (⏮ / ⏭ ile değiştir | ⏯ Aç/Kapat)";
            mp3Thread = new Thread(() -> {
                try (FileInputStream fis = new FileInputStream(sarki)) {
                    sesAygıt = new SesliAudioDevice();
                    sesAygıt.sesAyarla(sesSeviyesi);
                    mp3Player = new Player(fis, sesAygıt);
                    mp3Player.play();
                } catch (Exception ignored) {}
            });
            mp3Thread.setDaemon(true);
            mp3Thread.start();
        }

        private void sesDegistir(float delta) {
            sesSeviyesi = Math.max(0.0f, Math.min(1.0f, sesSeviyesi + delta));
            if (sesAygıt != null) sesAygıt.sesAyarla(sesSeviyesi);
            repaint();
        }

        void muzikDurdur() {
            muzikAcik = false;
            if (mp3Player != null) {
                try { mp3Player.close(); } catch (Exception ignored) {}
                mp3Player = null;
            }
            sesAygıt = null;
        }

        @Override
        public void removeNotify() {
            super.removeNotify();
            muzikDurdur();
        }

        private void etkilesim(Point tik) {
            // Müzik ve Ses kontrol butonları (her zaman çalışsın)
            if (tik != null) {
                if (oncekiBtnAlani.contains(tik)) { sarkiCal(-1); repaint(); return; }
                if (sonrakiBtnAlani.contains(tik)) { sarkiCal(1); repaint(); return; }
                if (oynatDurdurAlani.contains(tik)) {
                    if (muzikAcik) { muzikDurdur(); mesaj = "📻 Radyo durduruldu."; }
                    else { sarkiCal(0); }
                    repaint();
                    return;
                }
                if (sesAzaltAlani.contains(tik)) { sesDegistir(-0.15f); return; }
                if (sesArtirAlani.contains(tik)) { sesDegistir(0.15f); return; }
            }
            if (bitti) return;

            // 0. Radyo kontrolü (tıklayınca veya yaklaşıp E basınca)
            boolean radyoyaYakin = px < 145 && py < 220;
            if ((tik != null && radyoAlani.contains(tik)) || (tik == null && radyoyaYakin)) {
                radyoTetikle();
                repaint();
                return;
            }

            Rectangle oyuncuYakin = new Rectangle(px - 35, py - 35, 120, 140);

            // 1. Tezgahtan ürün alma (sadece tezgahın hemen önündeyken!)
            for (TezgahUrun tu : tezgahUrunleri) {
                boolean tiklandi = tik != null && tu.rect().contains(tik);
                boolean tezgahOnu = py < 205 && Math.abs((px + 20) - (tu.x + 20)) < 48;
                if ((tik != null && tiklandi && py < 230) || (tik == null && tezgahOnu)) {
                    eldekiUrun = tu.ad;
                    mesaj = "Tezgahtan " + tu.ad + " aldın! Şimdi ilgili masaya götür.";
                    repaint();
                    return;
                }
            }

            // 2. Masaya servis etme (en yakın masayı seçer, bug olmaz)
            Masa enYakin = null;
            double enKisa = 160;
            for (Masa m : masalar) {
                if (m.siparis == null || m.yemeSuresi > 0) continue;
                if (tik != null && m.etkilesimAlani().contains(tik) && oyuncuYakin.intersects(m.etkilesimAlani())) {
                    enYakin = m;
                    break;
                }
                double dist = Math.hypot((px + 24) - (m.x + m.w / 2.0), (py + 40) - (m.y + m.h / 2.0));
                if (tik == null && dist < enKisa) {
                    enKisa = dist;
                    enYakin = m;
                }
            }
            if (enYakin != null) {
                if (eldekiUrun == null) {
                    mesaj = "Elin boş! Önce üstteki tezgahtan " + enYakin.siparis + " al.";
                } else if (eldekiUrun.equals(enYakin.siparis)) {
                    int kazanc = 100 + enYakin.sabir / 2;
                    skor += kazanc;
                    servisSayisi++;
                    eldekiUrun = null;
                    enYakin.yemeSuresi = 60;
                    mesaj = "Harika servis! +" + kazanc + " Puan (Bahşiş dahil)!";
                } else {
                    mesaj = "Yanlış sipariş! Bu müşteri " + enYakin.siparis + " istiyor (Q ile elini boşalt).";
                }
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            // Üst Bilgi Çubuğu
            g2.setColor(new Color(82, 48, 28));
            g2.fillRect(0, 0, getWidth(), 52);
            g2.setColor(new Color(255, 245, 238));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(String.format("Skor: %d  |  Servis: %d  |  Can: %s  |  Elindeki: %s",
                skor, servisSayisi, "❤".repeat(Math.max(0, can)), eldekiUrun == null ? "BOŞ" : eldekiUrun), 16, 22);
            g2.setColor(new Color(253, 186, 116));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(mesaj, 16, 42);

            // Sağ Üst Müzik Değiştirme ve Ses Kontrol Butonları
            g2.setColor(new Color(251, 146, 60));
            g2.fillRoundRect(oncekiBtnAlani.x, oncekiBtnAlani.y, oncekiBtnAlani.width, oncekiBtnAlani.height, 8, 8);
            g2.fillRoundRect(oynatDurdurAlani.x, oynatDurdurAlani.y, oynatDurdurAlani.width, oynatDurdurAlani.height, 8, 8);
            g2.fillRoundRect(sonrakiBtnAlani.x, sonrakiBtnAlani.y, sonrakiBtnAlani.width, sonrakiBtnAlani.height, 8, 8);

            g2.setColor(new Color(244, 114, 140));
            g2.fillRoundRect(sesAzaltAlani.x, sesAzaltAlani.y, sesAzaltAlani.width, sesAzaltAlani.height, 8, 8);
            g2.fillRoundRect(sesArtirAlani.x, sesArtirAlani.y, sesArtirAlani.width, sesArtirAlani.height, 8, 8);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString("<<", oncekiBtnAlani.x + 8, oncekiBtnAlani.y + 19);
            g2.drawString(muzikAcik ? "||" : "▶", oynatDurdurAlani.x + 15, oynatDurdurAlani.y + 19);
            g2.drawString(">>", sonrakiBtnAlani.x + 8, sonrakiBtnAlani.y + 19);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("-", sesAzaltAlani.x + 13, sesAzaltAlani.y + 19);
            g2.drawString("+", sesArtirAlani.x + 11, sesArtirAlani.y + 19);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString("🔊 " + Math.round(sesSeviyesi * 100) + "%", 756, 29);

            // Parke Kafe Zemini
            for (int y = 52; y < getHeight(); y += 40) {
                for (int x = 0; x < getWidth(); x += 40) {
                    g2.setColor(((x / 40 + y / 40) % 2 == 0) ? new Color(246, 231, 212) : new Color(238, 219, 194));
                    g2.fillRect(x, y, 40, 40);
                }
            }

            // Üst Duvar ve Barista Alanı
            g2.setColor(new Color(255, 228, 235));
            g2.fillRect(0, 52, getWidth(), 78);

            // Tezgah arkasındaki Barista (senin çizimin!)
            if (baristaImg != null) g2.drawImage(baristaImg, 395, 58, 48, 80, null);

            // Ahşap Kafe Tezgahı
            g2.setColor(new Color(146, 90, 50));
            g2.fillRect(30, 122, 805, 58);
            g2.setColor(new Color(186, 122, 72));
            g2.fillRect(34, 126, 797, 46);
            g2.setColor(new Color(82, 48, 28));
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(30, 122, 805, 58);

            // Tezgah solunda Retro Radyo (müzik açıksa nota simgesi görünür)
            if (radyoImg != null) g2.drawImage(radyoImg, 60, 130, 44, 40, null);
            if (muzikAcik) {
                g2.setColor(new Color(244, 114, 140));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("♪ ♫", 70, 122);
            }

            // Tezgahtaki 6 Piksel Ürün
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            for (TezgahUrun tu : tezgahUrunleri) {
                g2.setColor(new Color(255, 248, 240));
                g2.fillRoundRect(tu.x - 4, tu.y - 4, 48, 44, 8, 8);
                BufferedImage img = resimler.get(tu.ad);
                if (img != null) g2.drawImage(img, tu.x + 2, tu.y, 34, 34, null);
                g2.setColor(Color.WHITE);
                g2.drawString(tu.ad, tu.x - 2, tu.y + 52);
            }

            // Masalar, Sandalyeler ve Müşteriler
            for (Masa m : masalar) {
                // Piksel Sandalyeler (sol ve sağ)
                g2.setColor(new Color(120, 74, 42));
                g2.fillRect(m.x - 26, m.y + 14, 24, 42);
                g2.fillRect(m.x + m.w + 2, m.y + 14, 24, 42);
                g2.setColor(new Color(244, 114, 140));
                g2.fillRect(m.x - 22, m.y + 18, 16, 34);
                g2.fillRect(m.x + m.w + 6, m.y + 18, 16, 34);

                // Piksel Masa + Masa Örtüsü
                g2.setColor(new Color(110, 66, 38));
                g2.fillRoundRect(m.x, m.y, m.w, m.h, 10, 10);
                g2.setColor(new Color(166, 104, 62));
                g2.fillRoundRect(m.x + 5, m.y + 5, m.w - 10, m.h - 10, 8, 8);
                g2.setColor(new Color(255, 245, 247));
                g2.fillRect(m.x + 18, m.y + 14, m.w - 36, m.h - 28);

                // Oturan Müşteri
                if (m.siparis != null) {
                    BufferedImage mImg = (m.musteriTip == 0) ? musteri1Img : musteri2Img;
                    if (mImg != null) g2.drawImage(mImg, m.x - 36, m.y - 2, 40, 64, null);

                    if (m.yemeSuresi > 0) {
                        // Masada servis edilmiş ürün duruyor
                        BufferedImage uImg = resimler.get(m.siparis);
                        if (uImg != null) g2.drawImage(uImg, m.x + 38, m.y + 16, 34, 34, null);
                    } else {
                        // Sipariş Balonu
                        g2.setColor(Color.WHITE);
                        g2.fillRoundRect(m.x + 22, m.y - 54, 66, 46, 10, 10);
                        g2.setColor(new Color(244, 114, 140));
                        g2.setStroke(new BasicStroke(2));
                        g2.drawRoundRect(m.x + 22, m.y - 54, 66, 46, 10, 10);
                        BufferedImage uImg = resimler.get(m.siparis);
                        if (uImg != null) g2.drawImage(uImg, m.x + 38, m.y - 49, 34, 34, null);

                        // Sabır Çubuğu
                        g2.setColor(Color.LIGHT_GRAY);
                        g2.fillRect(m.x + 15, m.y - 62, 80, 6);
                        g2.setColor(m.sabir > 50 ? new Color(16, 185, 129) : m.sabir > 25 ? new Color(245, 158, 11) : new Color(239, 68, 68));
                        g2.fillRect(m.x + 15, m.y - 62, (int) (0.8 * m.sabir), 6);
                    }
                }
            }

            // Yürüyen Oyuncu (Senin çizdiğin Barista/Garson!)
            if (baristaImg != null) g2.drawImage(baristaImg, px, py, 48, 80, null);
            if (eldekiUrun != null) {
                BufferedImage elImg = resimler.get(eldekiUrun);
                if (elImg != null) g2.drawImage(elImg, px + 36, py + 24, 30, 30, null);
            }

            if (bitti) {
                g2.setColor(new Color(0, 0, 0, 185));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(253, 186, 116));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                g2.drawString("KAFE KAPANDI! TOPLAM SKOR: " + skor, 185, 270);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("Skorun kaydedildi! Tekrar oynamak için R tuşuna bas.", 235, 310);
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (bitti) return;
            sayac++;

            int hiz = 5;
            int nx = px + (sag ? hiz : 0) - (sol ? hiz : 0);
            int ny = py + (asagi ? hiz : 0) - (yukari ? hiz : 0);
            if (nx > 15 && nx < 805 && !masayaCarptiMi(nx, py)) px = nx;
            if (ny > 175 && ny < 500 && !masayaCarptiMi(px, ny)) py = ny;

            // Yeni müşteri gelsin
            if (sayac % 90 == 0) {
                for (int i = 0; i < masalar.length; i++) {
                    if (masalar[i].siparis == null) { musteriOturt(i); break; }
                }
            }

            // Müşteri sabrı ve yeme süresi
            if (sayac % 14 == 0) {
                for (Masa m : masalar) {
                    if (m.siparis == null) continue;
                    if (m.yemeSuresi > 0) {
                        m.yemeSuresi -= 5;
                        if (m.yemeSuresi <= 0) m.siparis = null;
                    } else {
                        m.sabir -= (1 + servisSayisi / 8);
                        if (m.sabir <= 0) {
                            m.siparis = null;
                            can--;
                            mesaj = "Bir müşteri çok bekleyip gitti!";
                            if (can <= 0) {
                                bitti = true;
                                OyunDAO.skorKaydet(kullaniciId, oyunAdi, skor);
                            }
                        }
                    }
                }
            }
            repaint();
        }

        private boolean masayaCarptiMi(int x, int y) {
            Rectangle r = new Rectangle(x + 12, y + 48, 24, 24);
            for (Masa m : masalar) {
                Rectangle kucukMasa = new Rectangle(m.x + 10, m.y + 10, m.w - 20, m.h - 20);
                if (r.intersects(kucukMasa)) return true;
            }
            return false;
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();
            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) yukari = true;
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) asagi = true;
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) sol = true;
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) sag = true;
            if (k == KeyEvent.VK_E || k == KeyEvent.VK_SPACE) etkilesim(null);
            if (k == KeyEvent.VK_Q) { eldekiUrun = null; mesaj = "Elini boşalttın."; }
            if (k == KeyEvent.VK_M) { muzikDurdur(); mesaj = "📻 Radyo susturuldu."; repaint(); }
            if (k == KeyEvent.VK_MINUS || k == KeyEvent.VK_SUBTRACT) sesDegistir(-0.15f);
            if (k == KeyEvent.VK_EQUALS || k == KeyEvent.VK_PLUS || k == KeyEvent.VK_ADD) sesDegistir(0.15f);
            if (k == KeyEvent.VK_R && bitti) {
                skor = 0; can = 3; servisSayisi = 0; bitti = false; eldekiUrun = null;
                for (Masa m : masalar) { m.siparis = null; m.yemeSuresi = 0; }
                musteriOturt(0); musteriOturt(1);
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
