package com.sanaltemsilcim.gorev4_academic.user;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
class AdminBootstrap {
    @Bean
    ApplicationRunner bootstrapAdmin(@Value("${app.bootstrap.email}") String eposta,
                                     @Value("${app.bootstrap.password}") String parola,
                                     AccountService accounts) {
        return args -> {
            if (eposta.isBlank() && parola.isBlank()) return;
            if (eposta.isBlank() || parola.isBlank()) throw new IllegalStateException("İlk yönetici için e-posta ve parola gerekli.");
            accounts.bootstrap(eposta,parola);
        };
    }

}
