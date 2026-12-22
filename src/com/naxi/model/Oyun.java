package com.naxi.model;

public class Oyun {
    private int id;
    private String ad;
    private String aciklama;
    private String kategori;
    private double fiyat;
    private String gorselYolu;
    private boolean aylikIndirim;
    private String oyuncuModu;
    private String hediyeEden; // Kütüphanede kimden hediye geldiğini göstermek için
    private boolean oynandiMi;

    public Oyun(int id, String ad, String aciklama, String kategori,
                double fiyat, String gorselYolu, boolean aylikIndirim, String oyuncuModu) {
        this.id = id;
        this.ad = ad;
        this.aciklama = aciklama;
        this.kategori = kategori;
        this.fiyat = fiyat;
        this.gorselYolu = gorselYolu;
        this.aylikIndirim = aylikIndirim;
        this.oyuncuModu = oyuncuModu;
    }

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getAciklama() { return aciklama; }
    public String getKategori() { return kategori; }
    public double getFiyat() { return fiyat; }
    public String getGorselYolu() { return gorselYolu; }
    public boolean isAylikIndirim() { return aylikIndirim; }
    public String getOyuncuModu() { return oyuncuModu; }
    public String getHediyeEden() { return hediyeEden; }
    public void setHediyeEden(String hediyeEden) { this.hediyeEden = hediyeEden; }
    public boolean isOynandiMi() { return oynandiMi; }
    public void setOynandiMi(boolean oynandiMi) { this.oynandiMi = oynandiMi; }
}