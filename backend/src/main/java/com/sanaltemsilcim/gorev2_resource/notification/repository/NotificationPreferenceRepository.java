package com.sanaltemsilcim.gorev2_resource.notification.repository;

import com.sanaltemsilcim.gorev2_resource.notification.entity.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {

    List<NotificationPreference> findByKullaniciId(Long kullaniciId);

    Optional<NotificationPreference> findByKullaniciIdAndBildirimTipi(Long kullaniciId, String bildirimTipi);
}