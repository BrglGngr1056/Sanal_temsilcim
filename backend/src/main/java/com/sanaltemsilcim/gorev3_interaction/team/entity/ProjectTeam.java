package com.sanaltemsilcim.gorev3_interaction.team.entity;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Tablo: proje_ekip Ekibi oluşturan öğrenci (olusturan_id) otomatik olarak LEADER rolünde ilk
 * üyedir. Kontenjan (kontenjan kolonu) takımın alabileceği en fazla üye sayısıdır. Nesneyi doğrudan
 * kurmak yerine {@code team.builder.TeamBuilder} kullanılır (Builder Pattern).
 */
@Entity
@Table(name = "proje_ekip")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProjectTeam {

    public static final int MIN_QUOTA = 2;
    public static final int MAX_QUOTA = 8;
    public static final int DEFAULT_QUOTA = 5;
    public static final String ROLE_LEADER = "LEADER";
    public static final String ROLE_MEMBER = "MEMBER";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ekip_id")
    private Long id;

    @Column(name = "acilan_ders_id", nullable = false, updatable = false)
    private Long acilanDersId;

    @Column(name = "ad", nullable = false, length = 150)
    private String name;

    /** Takımın alabileceği en fazla üye sayısı (2..8). */
    @Column(name = "kontenjan", nullable = false)
    private int quota;

    /** kullanici.kullanici_id — ekibi oluşturan, aynı zamanda takım lideri. */
    @Column(name = "olusturan_id", nullable = false, updatable = false)
    private Long leaderId;

    @CreationTimestamp
    @Column(name = "olusturma_tarihi", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TeamMember> members = new ArrayList<>();

    public ProjectTeam(Long acilanDersId, String name, int quota, Long leaderId) {
        this.acilanDersId = acilanDersId;
        this.name = name;
        this.quota = quota;
        this.leaderId = leaderId;
        addMember(leaderId, ROLE_LEADER);
    }

    public TeamMember addMember(Long studentId, String role) {
        TeamMember member = new TeamMember(this, studentId, role);
        members.add(member);
        return member;
    }

    public void removeMember(TeamMember member) {
        members.remove(member);
    }

    public int memberCount() {
        return members.size();
    }

    public boolean isFull() {
        return members.size() >= quota;
    }

    public int remainingSlots() {
        return Math.max(0, quota - members.size());
    }

    public boolean hasMember(Long studentId) {
        for (TeamMember member : members) {
            if (member.getStudentId().equals(studentId)) {
                return true;
            }
        }
        return false;
    }
}
