package com.sanaltemsilcim.gorev2_resource.document.proxy;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;
import com.sanaltemsilcim.gorev2_resource.document.repository.DocumentRepository;
import com.sanaltemsilcim.gorev2_resource.document.service.FileStorageService;

import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component("realDocumentAccess")
public class RealDocumentAccess implements DocumentAccess {

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;

    public RealDocumentAccess(
            DocumentRepository documentRepository, FileStorageService fileStorageService) {
        this.documentRepository = documentRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    // TASARIM KALIBI | Proxy | Gerçek bileşen dosyanın içeriğini depodan okur. Erişim kontrolünü
    // AnswerKeyProxy üstlenir.
    public DocumentContent accessDocument(Long documentId, Long requesterId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            throw new NoSuchElementException("Doküman bulunamadı: " + documentId);
        }

        byte[] content = fileStorageService.readAllBytes(document.getStoredFileName());
        return new DocumentContent(document, content);
    }
}
