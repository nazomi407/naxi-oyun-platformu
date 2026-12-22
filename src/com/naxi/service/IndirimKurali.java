package com.naxi.service;

import com.naxi.model.Oyun;

public interface IndirimKurali {
    boolean aktifMi(Oyun oyun);
    int oran();
    String etiket();
}
