package com.sanaltemsilcim.gorev2_resource.notification.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Harici Mobil Push Bildirim Sağlayıcısı (FCM / APNs) arayüzünü simüle eden Adaptee sınıfı.
 */
@Component
public class FcmPushGateway {

    private static final Logger log = LoggerFactory.getLogger(FcmPushGateway.class);

    public void dispatchMobilePush(String targetTopic, String notificationHeader, String notificationBody, Map<String, String> metadata) {
        log.info("[FCM-GATEWAY] Topic={}, Header='{}', Body='{}', Meta={}",
                targetTopic, notificationHeader, notificationBody, metadata);
    }
}
