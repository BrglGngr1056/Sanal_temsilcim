package com.sanaltemsilcim.gorev3_interaction.request.entity;

import com.sanaltemsilcim.gorev3_interaction.request.state.RequestState;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * ER tablosu: talep
 * State Pattern'deki "Context". Durum geçiş kuralları {@link RequestState}
 * nesnelerine devredilir; entity yalnızca enum değerini kalıcılaştırır.
 * Durum değişikliklerinin geçmişi talep_durum_gecmis tablosunda ({@link RequestStatusHistory}) tutulur.
 */
@Entity
@Table(name = "talep")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "talep_id")
    private Long id;

    @Column(name = "acilan_ders_id", nullable = false)
    private Long acilanDersId;

    /** ogrenci_profil.kullanici_id */
    @Column(name = "ogrenci_id", nullable = false)
    private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "talep_tipi", nullable = false, length = 30)
    private RequestType type;

    @Column(name = "baslik", nullable = false, length = 255)
    private String subject;

    @Column(name = "aciklama", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 30)
    private RequestStatus status = RequestStatus.SUBMITTED;

    @CreationTimestamp
    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "guncelleme_tarihi", nullable = false)
    private Instant updatedAt;

    public StudentRequest(Long acilanDersId, Long studentId, RequestType type, String subject, String description) {
        this.acilanDersId = acilanDersId;
        this.studentId = studentId;
        this.type = type;
        this.subject = subject;
        this.description = description;
    }

    /**
     * Durumu State Pattern kurallarına göre değiştirir.
     *
     * @return değişiklikten önceki durum (geçmiş kaydı için)
     */
    public RequestStatus changeStatus(RequestStatus target) {
        RequestStatus previous = this.status;
        // TASARIM KALIBI | State | Geçiş kuralını mevcut duruma karşılık gelen RequestState uygulaması belirler.
        this.status = RequestState.of(previous).transitionTo(target).status();
        return previous;
    }
}
