package com.sanaltemsilcim.gorev2_resource.document.dto;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class DocumentUploadRequest {
    @NotNull(message = "Açılan ders ID zorunludur.")
    private Long acilanDersId;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long yukleyenId;

    private Long kategoriId;

    @NotBlank(message = "Başlık boş olamaz.")
    private String baslik;

    private String aciklama;
    private Document.DocumentType documentType;
    private Instant planlananYayinZamani;

    public DocumentUploadRequest() {}

    public DocumentUploadRequest(
            Long acilanDersId,
            Long yukleyenId,
            Long kategoriId,
            String baslik,
            String aciklama,
            Document.DocumentType documentType,
            Instant planlananYayinZamani) {
        this.acilanDersId = acilanDersId;
        this.yukleyenId = yukleyenId;
        this.kategoriId = kategoriId;
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.documentType = documentType;
        this.planlananYayinZamani = planlananYayinZamani;
    }

    public Long getAcilanDersId() {
        return acilanDersId;
    }

    public void setAcilanDersId(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
    }

    public Long getYukleyenId() {
        return yukleyenId;
    }

    public void setYukleyenId(Long yukleyenId) {
        this.yukleyenId = yukleyenId;
    }

    public Long getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(Long kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public Document.DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(Document.DocumentType documentType) {
        this.documentType = documentType;
    }

    public Instant getPlanlananYayinZamani() {
        return planlananYayinZamani;
    }

    public void setPlanlananYayinZamani(Instant planlananYayinZamani) {
        this.planlananYayinZamani = planlananYayinZamani;
    }
}
