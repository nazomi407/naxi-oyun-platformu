package com.naxi.service;

import com.naxi.model.Oyun;
import java.time.LocalDate;

public class AylikIndirim implements IndirimKurali {
    @Override
    public boolean aktifMi(Oyun oyun) {
        int gun = LocalDate.now().getDayOfMonth();
        return (gun == 12 || gun == 24) && oyun.isAylikIndirim();
    }

    @Override
    public int oran() {
        return 30;
    }

    @Override
    public String etiket() {
        return "%30 AYIN FIRSATI";
    }
}
