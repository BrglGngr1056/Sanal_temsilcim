package com.sanaltemsilcim.gorev2_resource.notification.repository;

import com.sanaltemsilcim.gorev2_resource.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByAliciKullaniciIdOrderByOlusturmaTarihiDesc(Long aliciKullaniciId);

    List<Notification> findByAliciKullaniciIdAndOkunduMiFalseOrderByOlusturmaTarihiDesc(Long aliciKullaniciId);

    long countByAliciKullaniciIdAndOkunduMiFalse(Long aliciKullaniciId);
}