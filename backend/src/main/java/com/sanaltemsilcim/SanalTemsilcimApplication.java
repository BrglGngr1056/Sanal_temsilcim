package com.sanaltemsilcim;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableAsync
@SpringBootApplication(exclude=UserDetailsServiceAutoConfiguration.class)
public class SanalTemsilcimApplication {
    public static void main(String[] args) {
        SpringApplication.run(SanalTemsilcimApplication.class, args);
    }
}
