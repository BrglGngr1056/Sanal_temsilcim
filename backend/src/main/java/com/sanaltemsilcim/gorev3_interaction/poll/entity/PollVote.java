package com.sanaltemsilcim.gorev3_interaction.poll.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * ER tablosu: anket_oy
 * Bir kullanıcı bir ankette yalnızca bir kez oy kullanabilir
 * (veritabanındaki uk_anket_oy_anket_kullanici kısıtı yarış durumlarına karşı son savunma hattıdır).
 */
@Entity
@Table(name = "anket_oy",
        uniqueConstraints = @UniqueConstraint(name = "uk_anket_oy_anket_kullanici",
                columnNames = {"anket_id", "kullanici_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PollVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oy_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anket_id", nullable = false)
    private Poll poll;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "secenek_id", nullable = false)
    private PollOption option;

    @Column(name = "kullanici_id", nullable = false)
    private Long voterId;

    @CreationTimestamp
    @Column(name = "oy_tarihi", nullable = false, updatable = false)
    private Instant votedAt;

    public PollVote(Poll poll, PollOption option, Long voterId) {
        this.poll = poll;
        this.option = option;
        this.voterId = voterId;
    }
}
