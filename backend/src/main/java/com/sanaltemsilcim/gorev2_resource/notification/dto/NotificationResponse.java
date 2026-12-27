package com.sanaltemsilcim.gorev2_resource.notification.dto;

import com.sanaltemsilcim.gorev2_resource.notification.entity.Notification;

import java.time.Instant;

public class NotificationResponse {
    private Long bildirimId;
    private Long aliciKullaniciId;
    private String bildirimTipi;
    private String referansTipi;
    private Long referansId;
    private String mesaj;
    private Boolean okunduMu;
    private Instant olusturmaTarihi;

    public NotificationResponse() {}

    public NotificationResponse(
            Long bildirimId,
            Long aliciKullaniciId,
            String bildirimTipi,
            String referansTipi,
            Long referansId,
            String mesaj,
            Boolean okunduMu,
            Instant olusturmaTarihi) {
        this.bildirimId = bildirimId;
        this.aliciKullaniciId = aliciKullaniciId;
        this.bildirimTipi = bildirimTipi;
        this.referansTipi = referansTipi;
        this.referansId = referansId;
        this.mesaj = mesaj;
        this.okunduMu = okunduMu;
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public Long getBildirimId() {
        return bildirimId;
    }

    public void setBildirimId(Long bildirimId) {
        this.bildirimId = bildirimId;
    }

    public Long getAliciKullaniciId() {
        return aliciKullaniciId;
    }

    public void setAliciKullaniciId(Long aliciKullaniciId) {
        this.aliciKullaniciId = aliciKullaniciId;
    }

    public String getBildirimTipi() {
        return bildirimTipi;
    }

    public void setBildirimTipi(String bildirimTipi) {
        this.bildirimTipi = bildirimTipi;
    }

    public String getReferansTipi() {
        return referansTipi;
    }

    public void setReferansTipi(String referansTipi) {
        this.referansTipi = referansTipi;
    }

    public Long getReferansId() {
        return referansId;
    }

    public void setReferansId(Long referansId) {
        this.referansId = referansId;
    }

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        this.mesaj = mesaj;
    }

    public Boolean getOkunduMu() {
        return okunduMu;
    }

    public void setOkunduMu(Boolean okunduMu) {
        this.okunduMu = okunduMu;
    }

    public Instant getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(Instant olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getBildirimId(),
                n.getAliciKullaniciId(),
                n.getBildirimTipi(),
                n.getReferansTipi(),
                n.getReferansId(),
                n.getMesaj(),
                n.getOkunduMi(),
                n.getOlusturmaTarihi() != null ? n.getOlusturmaTarihi().toInstant() : null);
    }
}
