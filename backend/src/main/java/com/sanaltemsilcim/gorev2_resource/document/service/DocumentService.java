package com.sanaltemsilcim.gorev2_resource.document.service;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;
import com.sanaltemsilcim.gorev2_resource.document.proxy.DocumentAccess;
import com.sanaltemsilcim.gorev2_resource.document.repository.DocumentRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DocumentService {

    private final FileStorageService fileStorageService;
    private final DocumentAccess documentAccess;
    private final DocumentRepository documentRepository;
    private final JdbcTemplate jdbc;

    public DocumentService(
            FileStorageService fileStorageService,
            DocumentAccess documentAccess,
            DocumentRepository documentRepository,
            JdbcTemplate jdbc) {
        this.fileStorageService = fileStorageService;
        this.documentAccess = documentAccess;
        this.documentRepository = documentRepository;
        this.jdbc = jdbc;
    }

    @Transactional
    public Document uploadDocument(
            Long acilanDersId,
            Long yukleyenId,
            Long kategoriId,
            String baslik,
            String aciklama,
            Document.DocumentType documentType,
            Instant planlananYayinZamani,
            String originalFilename,
            InputStream contentStream) {
        if (acilanDersId == null || yukleyenId == null) {
            throw new IllegalArgumentException("Açılan ders ID ve yükleyen ID zorunludur.");
        }
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException("Doküman başlığı boş olamaz.");
        }

        if (originalFilename == null
                || originalFilename.length() > 220
                || !originalFilename.matches("[\\p{L}\\p{N} _().-]+")
                || originalFilename.startsWith(".")
                || originalFilename.endsWith("."))
            throw new IllegalArgumentException("Geçersiz dosya adı.");
        String safeOriginalName = originalFilename;

        FileStorageService.StoredFile stored =
                fileStorageService.store(contentStream, safeOriginalName);
        String storedFileName = stored.getName();
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) fileStorageService.delete(storedFileName);
                    }
                });
        String checksum = stored.getChecksum();

        Document.DocumentType resolvedType = documentType;
        if (resolvedType == null) {
            resolvedType = Document.DocumentType.NORMAL;
        }
        boolean isPublishedNow =
                resolvedType != Document.DocumentType.ANSWER_KEY
                        || (planlananYayinZamani != null
                                && !Instant.now().isBefore(planlananYayinZamani));

        Document document = new Document();
        document.setAcilanDersId(acilanDersId);
        document.setYukleyenId(yukleyenId);
        if (kategoriId == null) {
            String categoryName = "Ders Notu";
            if (resolvedType == Document.DocumentType.ANSWER_KEY) {
                categoryName = "Cevap Anahtarı";
            }
            kategoriId =
                    jdbc.queryForObject(
                            "select kategori_id from dokuman_kategori where ad=?",
                            Long.class,
                            categoryName);
        }
        document.setKategoriId(kategoriId);
        document.setBaslik(baslik);
        document.setAciklama(aciklama);
        document.setOnayDurumu("BEKLIYOR");
        document.setYuklenmeTarihi(Instant.now());
        document.setDocumentType(resolvedType);
        document.setPlanlananYayinZamani(planlananYayinZamani);
        document.setYayinlandiMi(isPublishedNow);
        document.setStoredFileName(storedFileName);
        document.setOriginalFileName(safeOriginalName);
        document.setChecksum(checksum);

        Document saved = documentRepository.saveAndFlush(document);
        jdbc.update(
                """
insert into dokuman_versiyon(dokuman_id,versiyon_no,dosya_yolu,dosya_boyutu,mime_tipi,checksum)
values(?,1,?,?,?,?)
""",
                saved.getId(),
                storedFileName,
                stored.getSize(),
                fileStorageService.mediaType(safeOriginalName),
                checksum);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Document> listByCourseOffering(Long acilanDersId) {
        return documentRepository.findByAcilanDersId(acilanDersId);
    }

    @Transactional(readOnly = true)
    public Document getDocumentMetadata(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            throw new NoSuchElementException("Doküman bulunamadı: " + documentId);
        }
        return document;
    }

    @Transactional
    public DocumentAccess.DocumentContent downloadDocument(Long documentId, Long requesterId) {
        // TASARIM KALIBI | Proxy | Spring, DocumentAccess çağrısını @Primary olan AnswerKeyProxy
        // üzerinden geçirir.
        DocumentAccess.DocumentContent content =
                documentAccess.accessDocument(documentId, requesterId);
        jdbc.update(
                "insert into dokuman_indirme_log(dokuman_id,kullanici_id) values(?,?)",
                documentId,
                requesterId);
        return content;
    }

    public byte[] downloadDocumentContent(Long documentId, Long requesterId) {
        return downloadDocument(documentId, requesterId).getContent();
    }

    @Transactional
    public Document approveDocument(Long documentId, String onayDurumu) {
        if (onayDurumu == null
                || !java.util.Set.of("BEKLIYOR", "ONAYLANDI", "REDDEDILDI")
                        .contains(onayDurumu.toUpperCase(java.util.Locale.ROOT))) {
            throw new IllegalArgumentException("Onay durumu boş olamaz.");
        }
        Document document = getDocumentMetadata(documentId);
        document.setOnayDurumu(onayDurumu.toUpperCase(java.util.Locale.ROOT));
        return documentRepository.save(document);
    }

    @Transactional
    public Document publishAnswerKeyNow(Long documentId) {
        Document document = getDocumentMetadata(documentId);
        if (document.getDocumentType() != Document.DocumentType.ANSWER_KEY)
            throw new IllegalArgumentException("Belge cevap anahtarı değil.");
        document.setYayinlandiMi(true);
        if (document.getPlanlananYayinZamani() == null) {
            document.setPlanlananYayinZamani(Instant.now());
        }
        return documentRepository.save(document);
    }

    @Transactional
    public void deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            throw new NoSuchElementException("Silinecek doküman bulunamadı: " + documentId);
        }
        String storedFileName = document.getStoredFileName();
        documentRepository.delete(document);
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        fileStorageService.delete(storedFileName);
                    }
                });
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void publishScheduledAnswerKeys() {
        List<Document> dueAnswerKeys =
                documentRepository
                        .findByDocumentTypeAndYayinlandiMiFalseAndPlanlananYayinZamaniBefore(
                                Document.DocumentType.ANSWER_KEY, Instant.now());
        for (Document doc : dueAnswerKeys) {
            doc.setYayinlandiMi(true);
        }
    }
}
