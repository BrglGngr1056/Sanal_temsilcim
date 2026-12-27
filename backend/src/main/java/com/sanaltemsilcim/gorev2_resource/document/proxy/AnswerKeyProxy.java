package com.sanaltemsilcim.gorev2_resource.document.proxy;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;
import com.sanaltemsilcim.gorev2_resource.document.repository.DocumentRepository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Primary
@Component("answerKeyProxy")
public class AnswerKeyProxy implements DocumentAccess {

    private final DocumentAccess realDocumentAccess;
    private final DocumentRepository documentRepository;

    public AnswerKeyProxy(
            @Qualifier("realDocumentAccess") DocumentAccess realDocumentAccess,
            DocumentRepository documentRepository) {
        this.realDocumentAccess = realDocumentAccess;
        this.documentRepository = documentRepository;
    }

    @Override
    // TASARIM KALIBI | Proxy | Cevap anahtarının yayın ve erişim koşullarını gerçek dosya okuma
    // işleminden önce denetler.
    public DocumentContent accessDocument(Long documentId, Long requesterId) {
        Document document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            throw new NoSuchElementException("Doküman bulunamadı: " + documentId);
        }

        if (requesterId == null || !document.canDownload(requesterId)) {
            throw new IllegalStateException("Cevap anahtarı henüz erişime açık değil.");
        }

        // Yetki ve zaman kontrolü geçildiğinde asıl maliyetli dosya okuma işlemini RealSubject'e
        // delege et
        // TASARIM KALIBI | Proxy | Erişim koşulları sağlandığında dosya okuma işini
        // RealDocumentAccess'e devreder.
        return realDocumentAccess.accessDocument(documentId, requesterId);
    }
}
