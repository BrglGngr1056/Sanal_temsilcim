package com.sanaltemsilcim.gorev1_communication.announcement.dto;

import java.time.Instant;

public class AnnouncementResponse {
    private Long id;
    private Long groupId;
    private String title;
    private String content;
    private Instant publishAt;
    private Instant createdAt;

    public AnnouncementResponse() {}

    public AnnouncementResponse(
            Long id,
            Long groupId,
            String title,
            String content,
            Instant publishAt,
            Instant createdAt) {
        this.id = id;
        this.groupId = groupId;
        this.title = title;
        this.content = content;
        this.publishAt = publishAt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
