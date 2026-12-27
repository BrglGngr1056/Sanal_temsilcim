package com.sanaltemsilcim.gorev2_resource.notification.observer;

import com.sanaltemsilcim.common.AnnouncementReady;
import com.sanaltemsilcim.gorev2_resource.notification.adapter.NotificationSender;
import com.sanaltemsilcim.gorev2_resource.notification.entity.NotificationPreference;
import com.sanaltemsilcim.gorev2_resource.notification.repository.NotificationPreferenceRepository;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AnnouncementEventListener {

    private final List<NotificationSender> notificationSenders;
    private final AcademicAccess access;
    private final NotificationPreferenceRepository preferenceRepository;

    public AnnouncementEventListener(
            List<NotificationSender> notificationSenders,
            NotificationPreferenceRepository preferenceRepository,
            AcademicAccess access) {
        this.notificationSenders = notificationSenders;
        this.preferenceRepository = preferenceRepository;
        this.access = access;
    }

    // TASARIM KALIBI | Observer | AnnouncementReady olayını dinleyip duyuru alıcılarına bildirim
    // gönderir.
    @EventListener
    public void announce(AnnouncementReady event) {
        handleAnnouncementPublished(
                new AnnouncementPublishedEvent(
                        event.getId(),
                        event.getDers(),
                        event.getTip(),
                        event.getBaslik(),
                        event.getIcerik(),
                        access.recipients(event.getDers())));
    }

    private void handleAnnouncementPublished(AnnouncementPublishedEvent event) {
        if (event == null || event.getRecipientUserIds() == null) {
            return;
        }

        String type = event.getAnnouncementType() != null ? event.getAnnouncementType() : "GENEL";
        String formattedMessage =
                String.format("[%s] %s: %s", type, event.getTitle(), event.getContent());

        for (Long recipientId : event.getRecipientUserIds()) {
            Optional<NotificationPreference> prefOpt =
                    preferenceRepository.findByKullaniciIdAndBildirimTipi(recipientId, type);

            boolean pushEnabled =
                    prefOpt.map(p -> Boolean.TRUE.equals(p.getPushAktif())).orElse(true);
            boolean emailEnabled =
                    prefOpt.map(p -> Boolean.TRUE.equals(p.getEpostaAktif())).orElse(true);

            for (NotificationSender sender : notificationSenders) {
                if (sender.supportsChannel("IN_APP")) {
                    sender.send(
                            recipientId,
                            event.getTitle(),
                            formattedMessage,
                            "DERS_DUYURU",
                            event.getAnnouncementId());
                } else if (sender.supportsChannel("PUSH") && pushEnabled) {
                    sender.send(
                            recipientId,
                            event.getTitle(),
                            formattedMessage,
                            "DERS_DUYURU",
                            event.getAnnouncementId());
                } else if (sender.supportsChannel("EMAIL") && emailEnabled) {
                    sender.send(
                            recipientId,
                            event.getTitle(),
                            formattedMessage,
                            "DERS_DUYURU",
                            event.getAnnouncementId());
                }
            }
        }
    }
}
