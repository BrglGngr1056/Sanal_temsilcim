package com.sanaltemsilcim.gorev3_interaction.team.builder;

import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Builder Pattern: "Director". Hazır takım tariflerini (standart / özel) bilir ve builder
 * adımlarının sırasını yönetir; servis katmanı adım adım kurulumu bilmek zorunda kalmaz.
 */
@Component
// TASARIM KALIBI | Builder | Director standart ve özel takım için kurulum adımlarını sıraya koyar.
public class TeamDirector {

    /**
     * Standart takım: kontenjan = min(DEFAULT_QUOTA, dersKontenjanı), yalnızca lider. Üye sonradan
     * addMember ile eklenir.
     */
    public ProjectTeam buildStandardTeam(
            Long acilanDersId, String name, Long leaderId, int courseQuota) {
        return new StandardTeamBuilder()
                .course(acilanDersId)
                .name(name)
                .leader(leaderId)
                .quota(Math.min(ProjectTeam.DEFAULT_QUOTA, courseQuota))
                .courseQuota(courseQuota)
                .build();
    }

    /**
     * Özel takım: istenen kontenjan ve ilk üyelerle. quota null ise varsayılan kontenjan
     * kullanılır.
     */
    public ProjectTeam buildCustomTeam(
            Long acilanDersId,
            String name,
            Long leaderId,
            Integer quota,
            List<Long> memberIds,
            int courseQuota) {
        TeamBuilder builder =
                new StandardTeamBuilder()
                        .course(acilanDersId)
                        .name(name)
                        .leader(leaderId)
                        .quota(quota)
                        .courseQuota(courseQuota);
        if (memberIds != null) {
            for (Long studentId : memberIds) {
                builder.addMember(studentId);
            }
        }
        return builder.build();
    }
}
