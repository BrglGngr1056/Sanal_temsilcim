package com.sanaltemsilcim.gorev2_resource.document.dto;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;

import java.time.Instant;

public class DocumentResponse {
    private Long id;
    private Long acilanDersId;
    private Long yukleyenId;
    private Long kategoriId;
    private String baslik;
    private String aciklama;
    private String onayDurumu;
    private Instant yuklenmeTarihi;
    private Document.DocumentType documentType;
    private Instant planlananYayinZamani;
    private Boolean yayinlandiMi;
    private String originalFileName;
    private String checksum;

    public DocumentResponse() {}

    public DocumentResponse(
            Long id,
            Long acilanDersId,
            Long yukleyenId,
            Long kategoriId,
            String baslik,
            String aciklama,
            String onayDurumu,
            Instant yuklenmeTarihi,
            Document.DocumentType documentType,
            Instant planlananYayinZamani,
            Boolean yayinlandiMi,
            String originalFileName,
            String checksum) {
        this.id = id;
        this.acilanDersId = acilanDersId;
        this.yukleyenId = yukleyenId;
        this.kategoriId = kategoriId;
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.onayDurumu = onayDurumu;
        this.yuklenmeTarihi = yuklenmeTarihi;
        this.documentType = documentType;
        this.planlananYayinZamani = planlananYayinZamani;
        this.yayinlandiMi = yayinlandiMi;
        this.originalFileName = originalFileName;
        this.checksum = checksum;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getOnayDurumu() {
        return onayDurumu;
    }

    public void setOnayDurumu(String onayDurumu) {
        this.onayDurumu = onayDurumu;
    }

    public Instant getYuklenmeTarihi() {
        return yuklenmeTarihi;
    }

    public void setYuklenmeTarihi(Instant yuklenmeTarihi) {
        this.yuklenmeTarihi = yuklenmeTarihi;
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

    public Boolean getYayinlandiMi() {
        return yayinlandiMi;
    }

    public void setYayinlandiMi(Boolean yayinlandiMi) {
        this.yayinlandiMi = yayinlandiMi;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public static DocumentResponse from(Document doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getAcilanDersId(),
                doc.getYukleyenId(),
                doc.getKategoriId(),
                doc.getBaslik(),
                doc.getAciklama(),
                doc.getOnayDurumu(),
                doc.getYuklenmeTarihiInstant(),
                doc.getDocumentType(),
                doc.getPlanlananYayinZamani(),
                doc.getYayinlandiMi(),
                doc.getOriginalFileName(),
                doc.getChecksum());
    }
}
