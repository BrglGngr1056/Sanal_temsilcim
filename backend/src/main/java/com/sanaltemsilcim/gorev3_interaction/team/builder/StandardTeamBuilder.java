package com.sanaltemsilcim.gorev3_interaction.team.builder;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Builder Pattern: "ConcreteBuilder". Durum tutar, bu yüzden her takım için YENİ bir örnek
 * kullanılmalıdır (Spring bean'i değildir; TeamDirector her seferinde new ile üretir).
 */
public class StandardTeamBuilder implements TeamBuilder {

    private static final int MAX_NAME_LENGTH = 150;

    private static class PendingMember {
        private Long studentId;
        private String role;

        public PendingMember() {}

        public PendingMember(Long studentId, String role) {
            this.studentId = studentId;
            this.role = role;
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    private Long acilanDersId;
    private String name;
    private Long leaderId;
    private Integer quota;
    private Integer courseQuota;
    private final List<PendingMember> members = new ArrayList<>();

    @Override
    public TeamBuilder course(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
        return this;
    }

    @Override
    public TeamBuilder name(String name) {
        this.name = name;
        return this;
    }

    @Override
    public TeamBuilder leader(Long leaderId) {
        this.leaderId = leaderId;
        return this;
    }

    @Override
    public TeamBuilder quota(Integer quota) {
        this.quota = quota;
        return this;
    }

    @Override
    public TeamBuilder courseQuota(Integer courseQuota) {
        this.courseQuota = courseQuota;
        return this;
    }

    @Override
    public TeamBuilder addMember(Long studentId) {
        return addMember(studentId, ProjectTeam.ROLE_MEMBER);
    }

    @Override
    public TeamBuilder addMember(Long studentId, String role) {
        members.add(new PendingMember(studentId, role));
        return this;
    }

    @Override
    // TASARIM KALIBI | Builder | Adım adım toplanan bilgileri doğrular ve ProjectTeam nesnesini
    // oluşturur.
    public ProjectTeam build() {
        // 1) Zorunlu alanlar
        if (acilanDersId == null) {
            throw new BadRequestException("Takım için açılan ders (acilanDersId) belirtilmelidir.");
        }
        if (leaderId == null) {
            throw new BadRequestException("Takım lideri (leaderId) belirtilmelidir.");
        }
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Takım adı boş olamaz.");
        }
        String trimmedName = name.trim();
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            throw new BadRequestException(
                    "Takım adı en fazla %d karakter olabilir.".formatted(MAX_NAME_LENGTH));
        }

        // 2) Kontenjan kuralları
        int effectiveQuota = (quota == null) ? ProjectTeam.DEFAULT_QUOTA : quota;
        if (effectiveQuota < ProjectTeam.MIN_QUOTA || effectiveQuota > ProjectTeam.MAX_QUOTA) {
            throw new BusinessRuleException(
                    "INVALID_TEAM_QUOTA",
                    "Takım kontenjanı %d ile %d arasında olmalıdır (verilen: %d)."
                            .formatted(
                                    ProjectTeam.MIN_QUOTA, ProjectTeam.MAX_QUOTA, effectiveQuota));
        }
        if (courseQuota != null && effectiveQuota > courseQuota) {
            throw new BusinessRuleException(
                    "TEAM_QUOTA_EXCEEDS_COURSE_QUOTA",
                    "Takım kontenjanı (%d) dersin kontenjanını (%d) aşamaz."
                            .formatted(effectiveQuota, courseQuota));
        }

        // 3) Üye kuralları: lider + ek üyeler kontenjana sığmalı, tekrar olmamalı, ikinci lider
        // olmamalı
        int totalMembers = 1 + members.size();
        if (totalMembers > effectiveQuota) {
            throw new BusinessRuleException(
                    "TEAM_QUOTA_FULL",
                    "Üye sayısı (%d) takım kontenjanını (%d) aşıyor."
                            .formatted(totalMembers, effectiveQuota));
        }
        Set<Long> seen = new HashSet<>();
        seen.add(leaderId);
        for (PendingMember m : members) {
            if (m.getStudentId() == null) {
                throw new BadRequestException("Üye kimliği (studentId) boş olamaz.");
            }
            if (!seen.add(m.getStudentId())) {
                throw new BadRequestException(
                        "Aynı öğrenci takıma birden fazla kez eklenemez (studentId=%d)."
                                .formatted(m.getStudentId()));
            }
            if (ProjectTeam.ROLE_LEADER.equalsIgnoreCase(m.getRole())) {
                throw new BadRequestException(
                        "Takım lideri yalnızca takım oluşturulurken belirlenebilir.");
            }
        }

        // 4) Her şey geçerli: nesneyi üret
        ProjectTeam team = new ProjectTeam(acilanDersId, trimmedName, effectiveQuota, leaderId);
        for (PendingMember m : members) {
            String role =
                    (m.getRole() == null || m.getRole().isBlank())
                            ? ProjectTeam.ROLE_MEMBER
                            : m.getRole().trim();
            team.addMember(m.getStudentId(), role);
        }
        return team;
    }
}
