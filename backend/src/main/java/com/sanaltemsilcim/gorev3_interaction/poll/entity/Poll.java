package com.sanaltemsilcim.gorev3_interaction.poll.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** ER tablosu: anket */
@Entity
@Table(name = "anket")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "anket_id")
    private Long id;

    /** Anketin yapıldığı ders (acilan_ders.acilan_ders_id; akademik modülün tablosu). */
    @Column(name = "acilan_ders_id", nullable = false)
    private Long acilanDersId;

    /** Anketi oluşturan kullanıcı (kullanici.kullanici_id). */
    @Column(name = "olusturan_id", nullable = false)
    private Long createdBy;

    @Column(name = "soru_metni", nullable = false, length = 255)
    private String question;

    @Column(name = "aciklama")
    private String description;

    @Column(name = "bitis_zamani", nullable = false)
    private Instant expiresAt;

    @CreationTimestamp
    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<PollOption> options = new ArrayList<>();

    public Poll(Long acilanDersId, String question, String description, Long createdBy, Instant expiresAt) {
        this.acilanDersId = acilanDersId;
        this.question = question;
        this.description = description;
        this.createdBy = createdBy;
        this.expiresAt = expiresAt;
    }

    public void addOption(String text) {
        options.add(new PollOption(this, text, (short) (options.size() + 1)));
    }

    /**
     * ER'de "aktif" kolonu yok; anketi kapatmak bitiş zamanını şimdiye çekmektir.
     */
    public void close() {
        Instant now = Instant.now();
        if (expiresAt.isAfter(now)) {
            this.expiresAt = now;
        }
    }

    public boolean isOpenForVoting(Instant now) {
        return expiresAt.isAfter(now);
    }
}
