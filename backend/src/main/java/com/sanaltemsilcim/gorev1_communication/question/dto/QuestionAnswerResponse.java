package com.sanaltemsilcim.gorev1_communication.question.dto;

import java.time.Instant;

public class QuestionAnswerResponse {
    private Long id;
    private Long questionId;
    private String content;
    private Instant createdAt;

    public QuestionAnswerResponse() {}

    public QuestionAnswerResponse(Long id, Long questionId, String content, Instant createdAt) {
        this.id = id;
        this.questionId = questionId;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
