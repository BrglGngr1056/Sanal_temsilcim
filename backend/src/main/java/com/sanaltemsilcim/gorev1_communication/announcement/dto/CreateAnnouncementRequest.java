package com.sanaltemsilcim.gorev1_communication.announcement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class CreateAnnouncementRequest {
    @NotNull private Long groupId;
    @NotBlank private String title;
    @NotBlank private String content;
    private Instant publishAt;

    public CreateAnnouncementRequest() {}

    public CreateAnnouncementRequest(
            Long groupId, String title, String content, Instant publishAt) {
        this.groupId = groupId;
        this.title = title;
        this.content = content;
        this.publishAt = publishAt;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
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
