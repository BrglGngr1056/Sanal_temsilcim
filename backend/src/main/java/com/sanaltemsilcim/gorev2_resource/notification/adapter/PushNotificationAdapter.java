package com.sanaltemsilcim.gorev2_resource.notification.adapter;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PushNotificationAdapter implements NotificationSender {

    private final FcmPushGateway fcmPushGateway;

    public PushNotificationAdapter(FcmPushGateway fcmPushGateway) {
        this.fcmPushGateway = fcmPushGateway;
    }

    @Override
    public boolean supportsChannel(String channel) {
        return false; // Bu dağıtımda harici sağlayıcı yapılandırılmadı.
    }

    @Override
    // TASARIM KALIBI | Adapter | Ortak bildirim alanlarını kullanıcıya özel konu ve veri yüküne çevirerek FCM geçidine iletir.
    public void send(Long recipientUserId, String title, String message, String referenceType, Long referenceId) {
        String topic = "user_" + recipientUserId;
        Map<String, String> data = Map.of(
                "referenceType", referenceType != null ? referenceType : "GENEL",
                "referenceId", referenceId != null ? String.valueOf(referenceId) : "0"
        );
        fcmPushGateway.dispatchMobilePush(topic, title, message, data);
    }
}
