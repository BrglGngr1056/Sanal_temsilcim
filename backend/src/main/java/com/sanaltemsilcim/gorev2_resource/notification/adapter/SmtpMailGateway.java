package com.sanaltemsilcim.gorev2_resource.notification.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Harici E-posta Servisi (SMTP / SendGrid) arayüzünü temsil eden Adaptee sınıfı.
 */
@Component
public class SmtpMailGateway {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailGateway.class);

    public void sendRawEmail(String toAddress, String subject, String htmlContent) {
        log.info("[SMTP-GATEWAY] To={}, Subject='{}', Content='{}'", toAddress, subject, htmlContent);
    }
}
