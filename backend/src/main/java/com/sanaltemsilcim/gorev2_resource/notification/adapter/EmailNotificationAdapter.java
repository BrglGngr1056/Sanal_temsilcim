package com.sanaltemsilcim.gorev2_resource.notification.adapter;

import org.springframework.stereotype.Component;

@Component
public class EmailNotificationAdapter implements NotificationSender {

    private final SmtpMailGateway smtpMailGateway;

    public EmailNotificationAdapter(SmtpMailGateway smtpMailGateway) {
        this.smtpMailGateway = smtpMailGateway;
    }

    @Override
    public boolean supportsChannel(String channel) {
        return false; // Bu dağıtımda harici sağlayıcı yapılandırılmadı.
    }

    @Override
    // TASARIM KALIBI | Adapter | Ortak bildirim alanlarını e-posta adresi, konu ve HTML gövdesine çevirerek SMTP geçidine iletir.
    public void send(Long recipientUserId, String title, String message, String referenceType, Long referenceId) {
        String recipientEmail = "ogrenci-" + recipientUserId + "@sanaltemsilcim.edu.tr";
        String body = "<p>" + message + "</p><small>Ref: " + referenceType + " #" + referenceId + "</small>";
        smtpMailGateway.sendRawEmail(recipientEmail, title, body);
    }
}
