package com.sanaltemsilcim.gorev2_resource.document.proxy;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;

public interface DocumentAccess {

    public static class DocumentContent {
        private Document document;
        private byte[] content;

        public DocumentContent() {}

        public DocumentContent(Document document, byte[] content) {
            this.document = document;
            this.content = content;
        }

        public Document getDocument() {
            return document;
        }

        public void setDocument(Document document) {
            this.document = document;
        }

        public byte[] getContent() {
            return content;
        }

        public void setContent(byte[] content) {
            this.content = content;
        }
    }

    DocumentContent accessDocument(Long documentId, Long requesterId);
}
