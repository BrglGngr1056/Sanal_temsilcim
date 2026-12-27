package com.sanaltemsilcim.gorev1_communication.announcement.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class UpdateAnnouncementRequest {
    @NotBlank private String title;
    @NotBlank private String content;
    private Instant publishAt;

    public UpdateAnnouncementRequest() {}

    public UpdateAnnouncementRequest(String title, String content, Instant publishAt) {
        this.title = title;
        this.content = content;
        this.publishAt = publishAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getPublishAt() {
        return publishAt;
    }

    public void setPublishAt(Instant publishAt) {
        this.publishAt = publishAt;
    }
}
