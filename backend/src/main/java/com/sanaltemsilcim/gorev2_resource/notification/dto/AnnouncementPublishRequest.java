package com.sanaltemsilcim.gorev2_resource.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AnnouncementPublishRequest {
    @NotNull(message = "Açılan ders ID zorunludur.")
    private Long acilanDersId;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long olusturanId;

    private String duyuruTipi;

    @NotBlank(message = "Başlık boş olamaz.")
    private String baslik;

    @NotBlank(message = "İçerik boş olamaz.")
    private String icerik;

    private List<Long> recipientUserIds;

    public AnnouncementPublishRequest() {}

    public AnnouncementPublishRequest(
            Long acilanDersId,
            Long olusturanId,
            String duyuruTipi,
            String baslik,
            String icerik,
            List<Long> recipientUserIds) {
        this.acilanDersId = acilanDersId;
        this.olusturanId = olusturanId;
        this.duyuruTipi = duyuruTipi;
        this.baslik = baslik;
        this.icerik = icerik;
        this.recipientUserIds = recipientUserIds;
    }

    public Long getAcilanDersId() {
        return acilanDersId;
    }

    public void setAcilanDersId(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
    }

    public Long getOlusturanId() {
        return olusturanId;
    }

    public void setOlusturanId(Long olusturanId) {
        this.olusturanId = olusturanId;
    }

    public String getDuyuruTipi() {
        return duyuruTipi;
    }

    public void setDuyuruTipi(String duyuruTipi) {
        this.duyuruTipi = duyuruTipi;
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

    public List<Long> getRecipientUserIds() {
        return recipientUserIds;
    }

    public void setRecipientUserIds(List<Long> recipientUserIds) {
        this.recipientUserIds = recipientUserIds;
    }
}
