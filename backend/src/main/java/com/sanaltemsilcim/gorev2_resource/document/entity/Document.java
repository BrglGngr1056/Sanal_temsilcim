package com.sanaltemsilcim.gorev2_resource.document.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.OffsetDateTime;

@Entity
@Table(name = "dokuman")
public class Document {

    public enum DocumentType {
        NORMAL,
        ANSWER_KEY,
        COURSE_NOTE,
        SLIDE,
        EXAM_QUESTION,
        LAB_SHEET,
        OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dokuman_id")
    private Long dokumanId;

    @Column(name = "acilan_ders_id", nullable = false)
    private Long acilanDersId;

    @Column(name = "yukleyen_id", nullable = false)
    private Long yukleyenId;

    @Column(name = "kategori_id", nullable = false)
    private Long kategoriId;

    @Column(name = "baslik", nullable = false, length = 200)
    private String baslik;

    @Column(name = "aciklama", columnDefinition = "TEXT")
    private String aciklama;

    @Column(name = "onay_durumu", nullable = false, length = 20)
    private String onayDurumu = "BEKLIYOR";

    @Column(name = "yuklenme_tarihi", nullable = false)
    private OffsetDateTime yuklenmeTarihi;

    @Enumerated(EnumType.STRING)
    @Column(name = "dokuman_tipi", length = 30)
    private DocumentType documentType = DocumentType.NORMAL;

    @Column(name = "planlanan_yayin_zamani")
    private Instant planlananYayinZamani;

    @Column(name = "yayinlandi_mi")
    private Boolean yayinlandiMi = false;

    @Column(name = "depolanan_dosya_adi", length = 255)
    private String storedFileName;

    @Column(name = "orijinal_dosya_adi", length = 255)
    private String originalFileName;

    @Column(name = "sha256_ozet", length = 64)
    private String checksum;

    @PrePersist
    protected void onCreate() {
        if (yuklenmeTarihi == null) {
            yuklenmeTarihi = OffsetDateTime.now();
        }
        if (onayDurumu == null) {
            onayDurumu = "BEKLIYOR";
        }
        if (documentType == null) {
            documentType = DocumentType.NORMAL;
        }
        if (yayinlandiMi == null) {
            yayinlandiMi = false;
        }
        if (kategoriId == null) {
            kategoriId = 1L;
        }
    }

    public Long getId() {
        return dokumanId;
    }

    public void setId(Long id) {
        this.dokumanId = id;
    }

    public Long getDokumanId() {
        return dokumanId;
    }

    public void setDokumanId(Long dokumanId) {
        this.dokumanId = dokumanId;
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

    public OffsetDateTime getYuklenmeTarihi() {
        return yuklenmeTarihi;
    }

    public Instant getYuklenmeTarihiInstant() {
        return yuklenmeTarihi != null ? yuklenmeTarihi.toInstant() : null;
    }

    public void setYuklenmeTarihi(OffsetDateTime yuklenmeTarihi) {
        this.yuklenmeTarihi = yuklenmeTarihi;
    }

    public void setYuklenmeTarihi(Instant instant) {
        this.yuklenmeTarihi = instant != null ? instant.atOffset(OffsetDateTime.now().getOffset()) : null;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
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

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    // Ders yöneticileri yayın öncesinde yalnızca kendi cevap anahtarlarını indirebilir.
    public boolean canDownload(long requesterId) {
        return getDocumentType() != DocumentType.ANSWER_KEY || available() || getYukleyenId().equals(requesterId);
    }

    public boolean available() {
        if (!"ONAYLANDI".equals(getOnayDurumu())) return false;
        return getDocumentType()!=Document.DocumentType.ANSWER_KEY || Boolean.TRUE.equals(getYayinlandiMi())
                || (getPlanlananYayinZamani()!=null && !getPlanlananYayinZamani().isAfter(java.time.Instant.now()));
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }
}
