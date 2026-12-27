package com.sanaltemsilcim.gorev1_communication.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SimilarityCheckRequest {
    @NotNull private Long groupId;
    @NotBlank private String content;

    public SimilarityCheckRequest() {}

    public SimilarityCheckRequest(Long groupId, String content) {
        this.groupId = groupId;
        this.content = content;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
