package com.sanaltemsilcim.gorev2_resource.notification.service;

import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev1_communication.announcement.entity.Announcement;
import com.sanaltemsilcim.gorev1_communication.announcement.service.AnnouncementService;
import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationPreferenceRequest;
import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationResponse;
import com.sanaltemsilcim.gorev2_resource.notification.entity.Notification;
import com.sanaltemsilcim.gorev2_resource.notification.entity.NotificationPreference;
import com.sanaltemsilcim.gorev2_resource.notification.repository.NotificationPreferenceRepository;
import com.sanaltemsilcim.gorev2_resource.notification.repository.NotificationRepository;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class NotificationService {

    private final AnnouncementService announcements;
    private final AcademicAccess access;
    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;

    public NotificationService(
            AnnouncementService announcements,
            AcademicAccess access,
            NotificationRepository notificationRepository,
            NotificationPreferenceRepository preferenceRepository) {
        this.announcements = announcements;
        this.access = access;
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional
    public AnnouncementRecord publishAnnouncement(
            Long acilanDersId,
            Long olusturanId,
            String duyuruTipi,
            String baslik,
            String icerik,
            List<Long> recipientUserIds) {
        return AnnouncementRecord.from(
                announcements.createForCourse(acilanDersId, duyuruTipi, baslik, icerik, null));
    }

    @Transactional(readOnly = true)
    public List<AnnouncementRecord> listByCourseOffering(Long acilanDersId) {
        List<AnnouncementRecord> responses = new ArrayList<>();
        for (Announcement announcement : announcements.listForCourse(acilanDersId)) {
            responses.add(AnnouncementRecord.from(announcement));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUserNotifications(Long userId, boolean unreadOnly) {
        List<Notification> notifications;
        if (unreadOnly) {
            notifications =
                    notificationRepository
                            .findByAliciKullaniciIdAndOkunduMiFalseOrderByOlusturmaTarihiDesc(
                                    userId);
        } else {
            notifications =
                    notificationRepository.findByAliciKullaniciIdOrderByOlusturmaTarihiDesc(userId);
        }
        List<NotificationResponse> responses = new ArrayList<>();
        for (Notification notification : notifications) {
            responses.add(NotificationResponse.from(notification));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByAliciKullaniciIdAndOkunduMiFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification == null) {
            throw new NoSuchElementException("Bildirim bulunamadı: " + notificationId);
        }
        if (notification.getAliciKullaniciId() != access.userId()) throw ApiProblem.forbidden();
        notification.setOkunduMi(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread =
                notificationRepository
                        .findByAliciKullaniciIdAndOkunduMiFalseOrderByOlusturmaTarihiDesc(userId);
        for (Notification n : unread) {
            n.setOkunduMi(true);
        }
        notificationRepository.saveAll(unread);
    }

    @Transactional
    public NotificationPreference updatePreferences(NotificationPreferenceRequest request) {
        Long userId = request.getKullaniciId();
        String type = request.getBildirimTipi();
        NotificationPreference pref =
                preferenceRepository.findByKullaniciIdAndBildirimTipi(userId, type).orElse(null);
        if (pref == null) {
            pref = new NotificationPreference();
            pref.setKullaniciId(userId);
            pref.setBildirimTipi(type);
        }
        if (request.getPushAktif() != null) {
            pref.setPushAktif(request.getPushAktif());
        }
        if (request.getEpostaAktif() != null) {
            pref.setEpostaAktif(request.getEpostaAktif());
        }
        return preferenceRepository.save(pref);
    }

    @Transactional(readOnly = true)
    public List<NotificationPreference> getPreferences(Long userId) {
        return preferenceRepository.findByKullaniciId(userId);
    }

    public static class AnnouncementRecord {
        private Long duyuruId;
        private Long acilanDersId;
        private Long olusturanId;
        private String duyuruTipi;
        private String baslik;
        private String icerik;
        private Instant olusturmaTarihi;

        public AnnouncementRecord() {}

        public AnnouncementRecord(
                Long duyuruId,
                Long acilanDersId,
                Long olusturanId,
                String duyuruTipi,
                String baslik,
                String icerik,
                Instant olusturmaTarihi) {
            this.duyuruId = duyuruId;
            this.acilanDersId = acilanDersId;
            this.olusturanId = olusturanId;
            this.duyuruTipi = duyuruTipi;
            this.baslik = baslik;
            this.icerik = icerik;
            this.olusturmaTarihi = olusturmaTarihi;
        }

        public Long getDuyuruId() {
            return duyuruId;
        }

        public void setDuyuruId(Long duyuruId) {
            this.duyuruId = duyuruId;
        }

        public Long getAcilanDersId() {
            return acilanDersId;
        }

        public void setAcilanDersId(Long acilanDersId) {
            this.acilanDersId = acilanDersId;
        }

        public Long getOlusturanId() {
            return olusturanId;
        }

        public void setOlusturanId(Long olusturanId) {
            this.olusturanId = olusturanId;
        }

        public String getDuyuruTipi() {
            return duyuruTipi;
        }

        public void setDuyuruTipi(String duyuruTipi) {
            this.duyuruTipi = duyuruTipi;
        }

        public String getBaslik() {
            return baslik;
        }

        public void setBaslik(String baslik) {
            this.baslik = baslik;
        }

        public String getIcerik() {
            return icerik;
        }

        public void setIcerik(String icerik) {
            this.icerik = icerik;
        }

        public Instant getOlusturmaTarihi() {
            return olusturmaTarihi;
        }

        public void setOlusturmaTarihi(Instant olusturmaTarihi) {
            this.olusturmaTarihi = olusturmaTarihi;
        }

        public static AnnouncementRecord from(Announcement entity) {
            return new AnnouncementRecord(
                    entity.getId(),
                    entity.getGroupId(),
                    entity.getTeacherId(),
                    entity.getType(),
                    entity.getTitle(),
                    entity.getContent(),
                    entity.getCreatedAt());
        }
    }
}
