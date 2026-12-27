package com.sanaltemsilcim.gorev2_resource.document.repository;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByAcilanDersId(Long acilanDersId);

    List<Document> findByAcilanDersIdAndOnayDurumu(Long acilanDersId, String onayDurumu);

    List<Document> findByYukleyenId(Long yukleyenId);

    List<Document> findByDocumentTypeAndYayinlandiMiFalseAndPlanlananYayinZamaniBefore(
            Document.DocumentType documentType,
            Instant time
    );
}
