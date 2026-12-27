package com.sanaltemsilcim.gorev2_resource.notification.dto;

import jakarta.validation.constraints.NotBlank;

public class NotificationPreferenceRequest {
    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long kullaniciId;

    @NotBlank(message = "Bildirim tipi zorunludur.")
    private String bildirimTipi;

    private Boolean pushAktif;
    private Boolean epostaAktif;

    public NotificationPreferenceRequest() {}

    public NotificationPreferenceRequest(
            Long kullaniciId, String bildirimTipi, Boolean pushAktif, Boolean epostaAktif) {
        this.kullaniciId = kullaniciId;
        this.bildirimTipi = bildirimTipi;
        this.pushAktif = pushAktif;
        this.epostaAktif = epostaAktif;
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
