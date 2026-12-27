package com.sanaltemsilcim.gorev2_resource.document.controller;

import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev2_resource.document.dto.DocumentResponse;
import com.sanaltemsilcim.gorev2_resource.document.dto.DocumentUploadRequest;
import com.sanaltemsilcim.gorev2_resource.document.entity.Document;
import com.sanaltemsilcim.gorev2_resource.document.proxy.DocumentAccess;
import com.sanaltemsilcim.gorev2_resource.document.service.DocumentService;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final AcademicAccess access;

    public DocumentController(DocumentService documentService, AcademicAccess access) {
        this.documentService = documentService;
        this.access = access;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> upload(
            @Valid @RequestPart("metadata") DocumentUploadRequest request,
            @RequestPart("file") MultipartFile file)
            throws IOException {
        access.requireManage(request.getAcilanDersId());
        if (file.isEmpty() || file.getSize() > 20L * 1024 * 1024) {
            throw new IllegalArgumentException("Yüklenecek dosya boş olamaz.");
        }
        Document created =
                documentService.uploadDocument(
                        request.getAcilanDersId(),
                        access.userId(),
                        request.getKategoriId(),
                        request.getBaslik(),
                        request.getAciklama(),
                        request.getDocumentType(),
                        request.getPlanlananYayinZamani(),
                        file.getOriginalFilename(),
                        file.getInputStream());
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentResponse.from(created));
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentResponse> getById(@PathVariable Long documentId) {
        return ResponseEntity.ok(DocumentResponse.from(readable(documentId)));
    }

    @GetMapping("/course-offerings/{acilanDersId}")
    public ResponseEntity<List<DocumentResponse>> listByCourseOffering(
            @PathVariable Long acilanDersId) {
        access.requireRead(acilanDersId);
        boolean manager = access.manages(acilanDersId);
        List<DocumentResponse> list = new ArrayList<>();
        for (Document doc : documentService.listByCourseOffering(acilanDersId)) {
            if (manager || doc.available()) {
                list.add(DocumentResponse.from(doc));
            }
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long documentId) {
        Document doc = readable(documentId);
        if (!doc.canDownload(access.userId())) throw ApiProblem.missing();
        DocumentAccess.DocumentContent downloaded =
                documentService.downloadDocument(documentId, access.userId());
        String filename = downloaded.getDocument().getOriginalFileName();
        if (filename == null) {
            filename = "document-" + documentId;
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        org.springframework.http.ContentDisposition.attachment()
                                .filename(filename, java.nio.charset.StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(downloaded.getContent());
    }

    @PatchMapping("/{documentId}/approval")
    public ResponseEntity<DocumentResponse> updateApproval(
            @PathVariable Long documentId, @RequestParam String status) {
        access.requireManage(documentService.getDocumentMetadata(documentId).getAcilanDersId());
        Document updated = documentService.approveDocument(documentId, status);
        return ResponseEntity.ok(DocumentResponse.from(updated));
    }

    @PatchMapping("/{documentId}/publish")
    public ResponseEntity<DocumentResponse> publishNow(@PathVariable Long documentId) {
        access.requireManage(documentService.getDocumentMetadata(documentId).getAcilanDersId());
        Document updated = documentService.publishAnswerKeyNow(documentId);
        return ResponseEntity.ok(DocumentResponse.from(updated));
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> delete(@PathVariable Long documentId) {
        access.requireManage(documentService.getDocumentMetadata(documentId).getAcilanDersId());
        documentService.deleteDocument(documentId);
        return ResponseEntity.noContent().build();
    }

    private Document readable(long id) {
        Document doc = documentService.getDocumentMetadata(id);
        access.requireRead(doc.getAcilanDersId());
        if (!access.manages(doc.getAcilanDersId()) && !doc.available()) throw ApiProblem.missing();
        return doc;
    }
}
