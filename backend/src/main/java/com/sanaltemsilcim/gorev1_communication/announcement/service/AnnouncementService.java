package com.sanaltemsilcim.gorev1_communication.announcement.service;

import com.sanaltemsilcim.common.AnnouncementReady;
import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev1_communication.announcement.dto.*;
import com.sanaltemsilcim.gorev1_communication.announcement.entity.Announcement;
import com.sanaltemsilcim.gorev1_communication.announcement.repository.AnnouncementRepository;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnnouncementService {
    private final AnnouncementRepository repository;
    private final AcademicAccess access;
    private final JdbcTemplate jdbc;
    private final ApplicationEventPublisher events;

    public AnnouncementService(
            AnnouncementRepository repository,
            AcademicAccess access,
            JdbcTemplate jdbc,
            ApplicationEventPublisher events) {
        this.repository = repository;
        this.access = access;
        this.jdbc = jdbc;
        this.events = events;
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(CreateAnnouncementRequest request) {
        return toResponse(
                createForCourse(
                        access.course(request.getGroupId()),
                        "Genel",
                        request.getTitle(),
                        request.getContent(),
                        request.getPublishAt()));
    }

    @Transactional
    public Announcement createForCourse(
            long ders, String tip, String baslik, String icerik, Instant zaman) {
        access.requireManage(ders);
        if (baslik.isBlank() || baslik.length() > 200 || icerik.isBlank())
            throw ApiProblem.invalid("Duyuru başlığı ve içeriği geçersiz.");
        Announcement duyuru = new Announcement();
        duyuru.setGroupId(ders);
        duyuru.setTeacherId(access.userId());
        duyuru.setTitle(baslik.strip());
        duyuru.setContent(icerik.strip());
        duyuru.setType(normalizeType(tip));
        if (zaman == null) {
            zaman = Instant.now();
        }
        duyuru.setPublishAt(zaman);
        return repository.saveAndFlush(duyuru);
    }

    public List<Announcement> listForCourse(long ders) {
        access.requireRead(ders);
        if (access.manages(ders)) {
            return repository.findByGroupIdOrderByCreatedAtDesc(ders);
        }
        return repository.findByGroupIdAndPublishAtLessThanEqualOrderByCreatedAtDesc(
                ders, Instant.now());
    }

    public List<AnnouncementResponse> getAnnouncementsByGroup(Long grup) {
        long courseId = access.course(grup);
        List<AnnouncementResponse> responses = new ArrayList<>();
        for (Announcement announcement : listForCourse(courseId)) {
            responses.add(toResponse(announcement, grup));
        }
        return responses;
    }

    public AnnouncementResponse getAnnouncementById(Long id) {
        Announcement duyuru = find(id);
        access.requireRead(duyuru.getGroupId());
        if (duyuru.getPublishAt().isAfter(Instant.now()) && !access.manages(duyuru.getGroupId()))
            throw ApiProblem.missing();
        return toResponse(duyuru);
    }

    @Transactional
    public AnnouncementResponse updateAnnouncement(Long id, UpdateAnnouncementRequest request) {
        Announcement duyuru = find(id);
        access.requireManage(duyuru.getGroupId());
        if (request.getTitle().length() > 200) throw ApiProblem.invalid("Duyuru başlığı çok uzun.");
        duyuru.setTitle(request.getTitle().strip());
        duyuru.setContent(request.getContent().strip());
        if (request.getPublishAt() != null) duyuru.setPublishAt(request.getPublishAt());
        return toResponse(repository.save(duyuru));
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        Announcement duyuru = find(id);
        access.requireManage(duyuru.getGroupId());
        repository.delete(duyuru);
    }

    @Scheduled(fixedDelayString = "${app.announcement.delay-ms:3000}")
    @Transactional
    public void publishScheduledAnnouncements() {
        List<AnnouncementReady> due =
                jdbc.query(
                        """
with bekleyen as (
    select duyuru_id from ders_duyuru where yayin_zamani<=now() and not bildirim_gonderildi
    order by yayin_zamani,duyuru_id limit 50 for update skip locked
)
update ders_duyuru d set bildirim_gonderildi=true from bekleyen b where d.duyuru_id=b.duyuru_id
returning d.duyuru_id,d.acilan_ders_id,d.duyuru_tipi,d.baslik,d.icerik
""",
                        (rs, i) ->
                                new AnnouncementReady(
                                        rs.getLong(1),
                                        rs.getLong(2),
                                        rs.getString(3),
                                        rs.getString(4),
                                        rs.getString(5)));
        // TASARIM KALIBI | Observer | Yayın zamanı gelen duyurular olay olarak yayımlanır. Resource
        // modülü bu olayları dinler.
        for (AnnouncementReady announcement : due) {
            events.publishEvent(announcement);
        }
    }

    private Announcement find(long id) {
        Announcement announcement = repository.findById(id).orElse(null);
        if (announcement == null) {
            throw ApiProblem.missing();
        }
        return announcement;
    }

    private AnnouncementResponse toResponse(Announcement a) {
        return toResponse(a, access.group(a.getGroupId()));
    }

    private AnnouncementResponse toResponse(Announcement a, long groupId) {
        return new AnnouncementResponse(
                a.getId(),
                groupId,
                a.getTitle(),
                a.getContent(),
                a.getPublishAt(),
                a.getCreatedAt());
    }

    private String normalizeType(String tip) {
        if (tip == null || tip.isBlank()) return "Genel";
        switch (tip) {
            case "Genel":
            case "GENEL":
                return "Genel";
            case "Ders Iptali":
            case "DERS_IPTALI":
                return "Ders Iptali";
            case "Telafi Dersi":
            case "TELAFI_DERSI":
                return "Telafi Dersi";
            default:
                throw ApiProblem.invalid("Duyuru tipi geçersiz.");
        }
    }
}
