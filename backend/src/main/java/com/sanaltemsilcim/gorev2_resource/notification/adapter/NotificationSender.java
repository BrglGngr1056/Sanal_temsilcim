package com.sanaltemsilcim.gorev2_resource.notification.adapter;

// TASARIM KALIBI | Adapter | Bildirim kanalları için ortak gönderim arayüzü. E-posta ve push adaptörleri bu sözleşmeyi uygular.
public interface NotificationSender {
    boolean supportsChannel(String channel);
    void send(Long recipientUserId, String title, String message, String referenceType, Long referenceId);
}