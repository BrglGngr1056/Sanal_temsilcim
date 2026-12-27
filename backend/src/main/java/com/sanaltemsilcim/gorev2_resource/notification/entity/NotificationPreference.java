package com.sanaltemsilcim.gorev2_resource.notification.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "bildirim_tercih",
        uniqueConstraints = @UniqueConstraint(columnNames = {"kullanici_id", "bildirim_tipi"})
)
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tercih_id")
    private Long tercihId;

    @Column(name = "kullanici_id", nullable = false)
    private Long kullaniciId;

    @Column(name = "bildirim_tipi", nullable = false, length = 40)
    private String bildirimTipi;

    @Column(name = "push_aktif", nullable = false)
    private Boolean pushAktif = true;

    @Column(name = "eposta_aktif", nullable = false)
    private Boolean epostaAktif = true;

    @PrePersist
    protected void onCreate() {
        if (pushAktif == null) {
            pushAktif = true;
        }
        if (epostaAktif == null) {
            epostaAktif = true;
        }
    }

    public Long getTercihId() {
        return tercihId;
    }

    public void setTercihId(Long tercihId) {
        this.tercihId = tercihId;
    }

    public Long getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(Long kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public String getBildirimTipi() {
        return bildirimTipi;
    }

    public void setBildirimTipi(String bildirimTipi) {
        this.bildirimTipi = bildirimTipi;
    }

    public Boolean getPushAktif() {
        return pushAktif;
    }

    public void setPushAktif(Boolean pushAktif) {
        this.pushAktif = pushAktif;
    }

    public Boolean getEpostaAktif() {
        return epostaAktif;
    }

    public void setEpostaAktif(Boolean epostaAktif) {
        this.epostaAktif = epostaAktif;
    }
}