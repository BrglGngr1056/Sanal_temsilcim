package com.sanaltemsilcim.gorev1_communication.announcement.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ders_duyuru")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "duyuru_id")
    private Long id;

    @Column(name = "acilan_ders_id", nullable = false)
    private Long groupId;

    @Column(name = "olusturan_id", nullable = false)
    private Long teacherId;

    @Column(name = "baslik", nullable = false)
    private String title;

    @Column(name = "icerik", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "yayin_zamani", nullable = false)
    private Instant publishAt;

    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name="duyuru_tipi")
    private String type;

    public String getType() { return type; }
    public void setType(String type) { this.type=type; }
    public Long getTeacherId() { return teacherId; }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getPublishAt() { return publishAt; }
    public void setPublishAt(Instant publishAt) { this.publishAt = publishAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
