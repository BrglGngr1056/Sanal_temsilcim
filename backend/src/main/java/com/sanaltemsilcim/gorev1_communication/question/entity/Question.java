package com.sanaltemsilcim.gorev1_communication.question.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "soru")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "soru_id")
    private Long id;

    @Column(name = "acilan_ders_id", nullable = false)
    private Long groupId;

    @Column(name = "yazar_ogrenci_id", nullable = false)
    private Long userId;

    @Column(name = "baslik", nullable = false)
    private String title;

    @Column(name = "icerik", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "anonim_mi", nullable = false)
    private boolean anonymous;

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public boolean isAnonymous() { return anonymous; }
    public void setAnonymous(boolean anonymous) { this.anonymous = anonymous; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
