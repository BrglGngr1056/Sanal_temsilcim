package com.sanaltemsilcim.gorev2_resource.notification.controller;

import com.sanaltemsilcim.gorev2_resource.notification.dto.AnnouncementPublishRequest;
import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationPreferenceRequest;
import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationResponse;
import com.sanaltemsilcim.gorev2_resource.notification.entity.NotificationPreference;
import com.sanaltemsilcim.gorev2_resource.notification.service.NotificationService;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final AcademicAccess access;

    public NotificationController(NotificationService notificationService, AcademicAccess access) {
        this.notificationService = notificationService;
        this.access = access;
    }

    @PostMapping("/announcements")
    public ResponseEntity<NotificationService.AnnouncementRecord> publishAnnouncement(
            @Valid @RequestBody AnnouncementPublishRequest request) {
        NotificationService.AnnouncementRecord created =
                notificationService.publishAnnouncement(
                        request.getAcilanDersId(),
                        access.userId(),
                        request.getDuyuruTipi(),
                        request.getBaslik(),
                        request.getIcerik(),
                        List.of());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/announcements/course-offerings/{acilanDersId}")
    public ResponseEntity<List<NotificationService.AnnouncementRecord>> listAnnouncements(
            @PathVariable Long acilanDersId) {
        return ResponseEntity.ok(notificationService.listByCourseOffering(acilanDersId));
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getUserNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return ResponseEntity.ok(
                notificationService.getUserNotifications(access.userId(), unreadOnly));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        return ResponseEntity.ok(
                Map.of("unreadCount", notificationService.getUnreadCount(access.userId())));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        notificationService.markAllAsRead(access.userId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/preferences")
    public ResponseEntity<NotificationPreference> updatePreferences(
            @Valid @RequestBody NotificationPreferenceRequest request) {
        return ResponseEntity.ok(
                notificationService.updatePreferences(
                        new NotificationPreferenceRequest(
                                access.userId(),
                                request.getBildirimTipi(),
                                request.getPushAktif(),
                                request.getEpostaAktif())));
    }

    @GetMapping("/preferences")
    public ResponseEntity<List<NotificationPreference>> getPreferences() {
        return ResponseEntity.ok(notificationService.getPreferences(access.userId()));
    }
}
