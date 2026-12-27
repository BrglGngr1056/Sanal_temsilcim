package com.sanaltemsilcim.gorev3_interaction.team.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Tablo: proje_ekip_uye
 * Veritabanı kısıtları:
 *  - uk_proje_ekip_uye_ekip_ogrenci : aynı ekipte aynı öğrenci bir kez
 *  - uk_proje_ekip_uye_ders_ogrenci : aynı derste öğrenci yalnızca tek takımda
 *  - fk (ekip_id, acilan_ders_id)   : üyenin dersi, takımın dersiyle aynı olmak zorunda
 */
@Entity
@Table(name = "proje_ekip_uye",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_proje_ekip_uye_ekip_ogrenci", columnNames = {"ekip_id", "ogrenci_id"}),
                @UniqueConstraint(name = "uk_proje_ekip_uye_ders_ogrenci", columnNames = {"acilan_ders_id", "ogrenci_id"})
        })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "uye_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ekip_id", nullable = false)
    private ProjectTeam team;

    /** Takımın dersi (denormalize): "bir öğrenci bir derste tek takımda" kuralını DB seviyesinde garanti eder. */
    @Column(name = "acilan_ders_id", nullable = false, updatable = false)
    private Long acilanDersId;

    /** ogrenci_profil.kullanici_id */
    @Column(name = "ogrenci_id", nullable = false)
    private Long studentId;

    @Column(name = "ekip_rolu", nullable = false, length = 50)
    private String role;

    @CreationTimestamp
    @Column(name = "katilma_tarihi", nullable = false, updatable = false)
    private Instant joinedAt;

    TeamMember(ProjectTeam team, Long studentId, String role) {
        this.team = team;
        this.acilanDersId = team.getAcilanDersId();
        this.studentId = studentId;
        this.role = role;
    }
}
