package com.naxi.service;

import com.naxi.model.Oyun;
import java.time.LocalDate;

public class KisIndirimi implements IndirimKurali {
    @Override
    public boolean aktifMi(Oyun oyun) {
        LocalDate bugun = LocalDate.now();
        int ay = bugun.getMonthValue();
        int gun = bugun.getDayOfMonth();
        return (ay == 12 && gun >= 28) || (ay == 1 && gun <= 7);
    }

    @Override
    public int oran() {
        return 25;
    }

    @Override
    public String etiket() {
        return "%25 KIŞ İNDİRİMİ";
    }
}
