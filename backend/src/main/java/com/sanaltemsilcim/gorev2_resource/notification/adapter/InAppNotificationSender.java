package com.sanaltemsilcim.gorev2_resource.notification.adapter;

import com.sanaltemsilcim.gorev2_resource.notification.dto.NotificationResponse;
import com.sanaltemsilcim.gorev2_resource.notification.entity.Notification;
import com.sanaltemsilcim.gorev2_resource.notification.repository.NotificationRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class InAppNotificationSender implements NotificationSender {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public InAppNotificationSender(
            NotificationRepository notificationRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.notificationRepository = notificationRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public boolean supportsChannel(String channel) {
        return "IN_APP".equalsIgnoreCase(channel);
    }

    @Override
    public void send(Long recipientUserId, String title, String message, String referenceType, Long referenceId) {
        Notification notification = new Notification();
        notification.setAliciKullaniciId(recipientUserId);
        notification.setBildirimTipi(referenceType != null ? referenceType : "GENEL");
        notification.setReferansTipi(referenceType);
        notification.setReferansId(referenceId);
        notification.setMesaj(message);
        notification.setOkunduMi(false);

        Notification saved = notificationRepository.save(notification);
        NotificationResponse payload = NotificationResponse.from(saved);

        // Gerçek zamanlı WebSocket üzerinden kullanıcıya gönder
        
        Runnable send = () -> messagingTemplate.convertAndSendToUser(recipientUserId.toString(),"/queue/notifications",payload);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { send.run(); }
            });
        } else send.run();
    }
}
