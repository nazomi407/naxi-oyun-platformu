package com.naxi.model;

public class Kullanici {
    private int id;
    private String kullaniciAdi;
    private String sifre;
    private double naxiPara;
    private boolean cevrimici;
    private String avatar;
    private boolean admin;

    public Kullanici(int id, String kullaniciAdi, String sifre, double naxiPara) {
        this(id, kullaniciAdi, sifre, naxiPara, false, "🎮", false);
    }

    public Kullanici(int id, String kullaniciAdi, String sifre, double naxiPara,
                     boolean cevrimici, String avatar, boolean admin) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.naxiPara = naxiPara;
        this.cevrimici = cevrimici;
        this.avatar = (avatar == null || avatar.isEmpty()) ? "🎮" : avatar;
        this.admin = admin;
    }

    public int getId() { return id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getSifre() { return sifre; }
    public double getNaxiPara() { return naxiPara; }
    public void setNaxiPara(double naxiPara) { this.naxiPara = naxiPara; }
    public boolean isCevrimici() { return cevrimici; }
    public void setCevrimici(boolean cevrimici) { this.cevrimici = cevrimici; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public boolean isAdmin() { return admin; }

    @Override
    public String toString() {
        return (cevrimici ? "🟢 " : "⚪ ") + avatar + " " + kullaniciAdi;
    }
}
