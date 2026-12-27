package com.sanaltemsilcim.gorev1_communication.question.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "cevap")
public class QuestionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cevap_id")
    private Long id;

    @Column(name = "soru_id", nullable = false)
    private Long questionId;

    @Column(name = "yazar_kullanici_id", nullable = false)
    private Long teacherId;

    @Column(name = "icerik", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name="resmi_cevap_mi")
    private boolean resmiCevap = true;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
