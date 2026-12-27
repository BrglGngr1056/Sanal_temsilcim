package com.sanaltemsilcim.gorev2_resource;

import com.sanaltemsilcim.gorev2_resource.document.entity.Document;
import com.sanaltemsilcim.gorev2_resource.document.service.DocumentService;
import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationPreferenceRequest;
import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationResponse;
import com.sanaltemsilcim.gorev2_resource.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = com.sanaltemsilcim.SanalTemsilcimApplication.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "app.storage.location=target/test-uploads",
        "app.flow-test.enabled=false"
})
class ResourceServiceApplicationTests {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private NotificationService notificationService;

    @Test
    void contextLoads() {
        assertNotNull(documentService);
        assertNotNull(notificationService);
    }

    @Test
    void answerKeyProxyBlocksBeforeScheduledTimeAndAllowsAfter() {
        Document locked = documentService.uploadDocument(
                10L, 1L, 1L,
                "Final Cevap Anahtari", "Aciklama",
                Document.DocumentType.ANSWER_KEY,
                Instant.now().plus(1, ChronoUnit.HOURS),
                "final_cevap.txt",
                new ByteArrayInputStream("1-A, 2-B".getBytes(StandardCharsets.UTF_8))
        );

        assertThrows(IllegalStateException.class, () ->
                documentService.downloadDocumentContent(locked.getId(), 999L)
        );

        // Yükleyen öğretim üyesinin kendisi erişebilmeli
        byte[] uploaderBytes = documentService.downloadDocumentContent(locked.getId(), 1L);
        assertEquals("1-A, 2-B", new String(uploaderBytes, StandardCharsets.UTF_8));

        // Zamanı geldiğinde veya manuel yayınlandığında öğrenci erişebilmeli
        documentService.publishAnswerKeyNow(locked.getId());
        byte[] studentBytes = documentService.downloadDocumentContent(locked.getId(), 999L);
        assertEquals("1-A, 2-B", new String(studentBytes, StandardCharsets.UTF_8));
    }

    @Test
    void observerAndAdapterPersistAndFilterNotifications() {
        notificationService.updatePreferences(new NotificationPreferenceRequest(
                200L, "DERS_IPTAL", false, false
        ));

        notificationService.publishAnnouncement(
                10L, 1L, "DERS_IPTAL",
                "Ders Iptali", "Bugunku ders iptal edildi.",
                List.of(200L, 201L)
        );

        List<NotificationResponse> user200Notifications = notificationService.getUserNotifications(200L, true);
        assertEquals(1, user200Notifications.size());
        assertFalse(user200Notifications.get(0).getOkunduMu());

        notificationService.markAsRead(user200Notifications.get(0).getBildirimId());
        assertEquals(0, notificationService.getUnreadCount(200L));
    }
}
