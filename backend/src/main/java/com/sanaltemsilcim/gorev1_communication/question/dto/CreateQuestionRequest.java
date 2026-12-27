package com.sanaltemsilcim.gorev1_communication.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateQuestionRequest {
    @NotNull private Long groupId;
    @NotBlank private String title;
    @NotBlank private String content;
    private boolean anonymous;

    public CreateQuestionRequest() {}

    public CreateQuestionRequest(Long groupId, String title, String content, boolean anonymous) {
        this.groupId = groupId;
        this.title = title;
        this.content = content;
        this.anonymous = anonymous;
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
}
