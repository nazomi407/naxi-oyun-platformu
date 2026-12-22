package com.naxi.model;

public class SepetOgesi {
    private Oyun oyun;
    private Kullanici hediyeKisi;

    public SepetOgesi(Oyun oyun, Kullanici hediyeKisi) {
        this.oyun = oyun;
        this.hediyeKisi = hediyeKisi;
    }

    public Oyun getOyun() { return oyun; }
    public Kullanici getHediyeKisi() { return hediyeKisi; }
    public boolean isHediyeMi() { return hediyeKisi != null; }
}
