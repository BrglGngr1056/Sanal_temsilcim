package com.sanaltemsilcim.gorev1_communication.announcement.repository;

import com.sanaltemsilcim.gorev1_communication.announcement.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findByGroupIdOrderByCreatedAtDesc(Long groupId);

    // Yayin zamani gelmemis duyurulari ogrenciye gostermemek icin
    List<Announcement> findByGroupIdAndPublishAtLessThanEqualOrderByCreatedAtDesc(
            Long groupId, Instant now);
}
