package com.naxi.service;

import com.naxi.model.Oyun;
import java.util.Arrays;
import java.util.List;

public class KampanyaServisi {
    // Polimorfizm: Farklı indirim kuralları tek bir IndirimKurali arayüzü üzerinden yönetilir
    private static final List<IndirimKurali> KURALLAR = Arrays.asList(
        new KisIndirimi(),
        new AylikIndirim()
    );

    public static boolean kisIndirimiAktifMi() {
        return KURALLAR.get(0).aktifMi(null);
    }

    public static boolean aylikIndirimGunuMu() {
        int gun = java.time.LocalDate.now().getDayOfMonth();
        return gun == 12 || gun == 24;
    }

    public static int indirimOraniGetir(Oyun oyun) {
        int enYuksek = 0;
        for (IndirimKurali kural : KURALLAR) {
            if (kural.aktifMi(oyun) && kural.oran() > enYuksek) {
                enYuksek = kural.oran();
            }
        }
        return enYuksek;
    }

    public static double indirimliFiyatGetir(Oyun oyun) {
        int oran = indirimOraniGetir(oyun);
        return oyun.getFiyat() * (100 - oran) / 100.0;
    }

    public static String indirimEtiketiGetir(Oyun oyun) {
        int enYuksek = 0;
        String secilenEtiket = "";
        for (IndirimKurali kural : KURALLAR) {
            if (kural.aktifMi(oyun) && kural.oran() > enYuksek) {
                enYuksek = kural.oran();
                secilenEtiket = kural.etiket();
            }
        }
        return secilenEtiket;
    }

    public static double kazanilanNaxiParaHesapla(double odenenTutar) {
        int yuzlukSayisi = (int) (odenenTutar / 100);
        return yuzlukSayisi * 10.0;
    }
}
