package com.sanaltemsilcim.gorev2_resource.notification.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bildirim")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bildirim_id")
    private Long bildirimId;

    @Column(name = "alici_kullanici_id", nullable = false)
    private Long aliciKullaniciId;

    @Column(name = "bildirim_tipi", nullable = false, length = 40)
    private String bildirimTipi;

    @Column(name = "referans_tipi", length = 40)
    private String referansTipi;

    @Column(name = "referans_id")
    private Long referansId;

    @Column(name = "mesaj", nullable = false, columnDefinition = "TEXT")
    private String mesaj;

    @Column(name = "okundu_mu", nullable = false)
    private Boolean okunduMi = false;

    @Column(name = "olusturma_tarihi", nullable = false)
    private OffsetDateTime olusturmaTarihi;

    @PrePersist
    protected void onCreate() {
        if (olusturmaTarihi == null) {
            olusturmaTarihi = OffsetDateTime.now();
        }
        if (okunduMi == null) {
            okunduMi = false;
        }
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

    public Boolean getOkunduMi() {
        return okunduMi;
    }

    public void setOkunduMi(Boolean okunduMi) {
        this.okunduMi = okunduMi;
    }

    public OffsetDateTime getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(OffsetDateTime olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }
}