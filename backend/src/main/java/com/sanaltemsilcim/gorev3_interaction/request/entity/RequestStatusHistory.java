package com.sanaltemsilcim.gorev3_interaction.request.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/** ER tablosu: talep_durum_gecmis */
@Entity
@Table(name = "talep_durum_gecmis")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RequestStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gecmis_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talep_id", nullable = false)
    private StudentRequest request;

    /** İlk kayıtta (talep açılırken) null. */
    @Enumerated(EnumType.STRING)
    @Column(name = "eski_durum", length = 30)
    private RequestStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "yeni_durum", nullable = false, length = 30)
    private RequestStatus newStatus;

    /** Değişikliği yapan kullanıcı (kullanici.kullanici_id), opsiyonel. */
    @Column(name = "degistiren_id")
    private Long changedBy;

    @CreationTimestamp
    @Column(name = "zaman_damgasi", nullable = false, updatable = false)
    private Instant changedAt;

    public RequestStatusHistory(StudentRequest request, RequestStatus oldStatus,
                                RequestStatus newStatus, Long changedBy) {
        this.request = request;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
    }
}
