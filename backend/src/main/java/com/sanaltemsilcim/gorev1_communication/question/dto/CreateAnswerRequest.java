package com.sanaltemsilcim.gorev1_communication.question.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateAnswerRequest {
    @NotBlank private String content;

    public CreateAnswerRequest() {}

    public CreateAnswerRequest(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
