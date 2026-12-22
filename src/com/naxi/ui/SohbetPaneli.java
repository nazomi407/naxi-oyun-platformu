package com.naxi.ui;

import com.naxi.dao.KullaniciDAO;
import com.naxi.model.Kullanici;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SohbetPaneli extends JPanel {
    private AnaPencere anaPencere;
    private JComboBox<Kullanici> arkadasSecici;
    private JTextArea mesajAlani;
    private JTextField girisKutusu;
    private Timer canliTimer;
    private String sonIcerik = "";

    public SohbetPaneli(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        setLayout(new BorderLayout(15, 15));
        setBackground(Tema.ARKA_PLAN);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ust.setBackground(Tema.ARKA_PLAN);
        ust.add(Tema.etiket("Canlı Arkadaş Sohbeti", 22, true, Tema.TURKUAZ));

        List<Kullanici> arkadaslar = KullaniciDAO.arkadaslariGetir(anaPencere.getAktifKullanici().getId());
        arkadasSecici = new JComboBox<>(arkadaslar.toArray(new Kullanici[0]));
        arkadasSecici.setPreferredSize(new Dimension(210, 32));

        ust.add(Box.createHorizontalStrut(15));
        ust.add(arkadasSecici);
        ust.add(Tema.etiket("🟢 Otomatik yenileniyor", 12, false, Tema.YAZI_GRI));

        mesajAlani = new JTextArea();
        mesajAlani.setEditable(false);
        mesajAlani.setBackground(Tema.KART_ARKA_PLAN);
        mesajAlani.setForeground(Tema.YAZI_BEYAZ);
        mesajAlani.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mesajAlani.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel alt = new JPanel(new BorderLayout(10, 0));
        alt.setBackground(Tema.ARKA_PLAN);
        girisKutusu = new JTextField();
        girisKutusu.setPreferredSize(new Dimension(0, 38));
        JButton gonderBtn = Tema.turkuazButon("Gönder");

        alt.add(girisKutusu, BorderLayout.CENTER);
        alt.add(gonderBtn, BorderLayout.EAST);

        arkadasSecici.addActionListener(e -> {
            sonIcerik = "";
            mesajlariYukle();
        });
        gonderBtn.addActionListener(e -> mesajGonder());
        girisKutusu.addActionListener(e -> mesajGonder());

        add(ust, BorderLayout.NORTH);
        add(new JScrollPane(mesajAlani), BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);

        mesajlariYukle();


        canliTimer = new Timer(2000, e -> mesajlariYukle());
        canliTimer.start();
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (canliTimer != null) canliTimer.stop();
    }

    private void mesajlariYukle() {
        Kullanici secilen = (Kullanici) arkadasSecici.getSelectedItem();
        if (secilen == null) {
            mesajAlani.setText("Sohbet etmek için önce Arkadaşlarım sekmesinden arkadaş eklemelisin.");
            return;
        }
        List<String> liste = KullaniciDAO.mesajlariGetir(anaPencere.getAktifKullanici().getId(), secilen.getId());
        String yeniIcerik = liste.isEmpty() ? "Henüz mesaj yok. İlk mesajı sen gönder!" : String.join("\n\n", liste);
        if (!yeniIcerik.equals(sonIcerik)) {
            sonIcerik = yeniIcerik;
            mesajAlani.setText(yeniIcerik);
            mesajAlani.setCaretPosition(mesajAlani.getDocument().getLength());
        }
    }

    private void mesajGonder() {
        Kullanici secilen = (Kullanici) arkadasSecici.getSelectedItem();
        String metin = girisKutusu.getText().trim();
        if (secilen == null || metin.isEmpty()) return;
        KullaniciDAO.mesajGonder(anaPencere.getAktifKullanici().getId(), secilen.getId(), metin);
        girisKutusu.setText("");
        mesajlariYukle();
    }
}
