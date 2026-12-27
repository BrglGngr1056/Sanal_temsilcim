package com.sanaltemsilcim.common;

public class AnnouncementReady {
    private long id;
    private long ders;
    private String tip;
    private String baslik;
    private String icerik;

    public AnnouncementReady() {}

    public AnnouncementReady(long id, long ders, String tip, String baslik, String icerik) {
        this.id = id;
        this.ders = ders;
        this.tip = tip;
        this.baslik = baslik;
        this.icerik = icerik;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getDers() {
        return ders;
    }

    public void setDers(long ders) {
        this.ders = ders;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
    }
}
