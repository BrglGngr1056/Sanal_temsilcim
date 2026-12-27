package com.sanaltemsilcim.gorev3_interaction.poll.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** ER tablosu: anket_secenek */
@Entity
@Table(name = "anket_secenek")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PollOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "secenek_id")
    private Long id;

    @Column(name = "secenek_metni", nullable = false, length = 255)
    private String text;

    /** Seçeneğin gösterim sırası (SMALLINT). */
    @Column(name = "sira", nullable = false)
    private Short sortOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anket_id", nullable = false)
    private Poll poll;

    PollOption(Poll poll, String text, short sortOrder) {
        this.poll = poll;
        this.text = text;
        this.sortOrder = sortOrder;
    }
}
