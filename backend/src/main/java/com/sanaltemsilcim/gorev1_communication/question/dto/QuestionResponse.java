package com.sanaltemsilcim.gorev1_communication.question.dto;

import java.time.Instant;

// Anonim soruda yazar alanı yanıt gövdesine eklenmez.
public class QuestionResponse {
    private Long id;
    private Long groupId;
    private String title;
    private String content;
    private boolean anonymous;
    private Instant createdAt;

    @com.fasterxml.jackson.annotation.JsonInclude(
            com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
    private Long userId;

    public QuestionResponse() {}

    public QuestionResponse(
            Long id,
            Long groupId,
            String title,
            String content,
            boolean anonymous,
            Instant createdAt,
            Long userId) {
        this.id = id;
        this.groupId = groupId;
        this.title = title;
        this.content = content;
        this.anonymous = anonymous;
        this.createdAt = createdAt;
        this.userId = userId;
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

    public boolean isAnonymous() {
        return anonymous;
    }

    public void setAnonymous(boolean anonymous) {
        this.anonymous = anonymous;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
