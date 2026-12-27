package com.sanaltemsilcim.gorev3_interaction.team.builder;

import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;

/**
 * Builder Pattern: "Builder" arayüzü. Takımı adım adım kurar; geçerlilik kuralları build() içinde denetlenir.
 * Akıcı (fluent) arayüz: her adım builder'ın kendisini döndürür.
 */
public interface TeamBuilder {

    TeamBuilder course(Long acilanDersId);

    TeamBuilder name(String name);

    TeamBuilder leader(Long leaderId);

    /** Takım kontenjanı; verilmezse ProjectTeam.DEFAULT_QUOTA kullanılır. */
    TeamBuilder quota(Integer quota);

    /** Dersin kontenjanı (acilan_ders.kontenjan): takım kontenjanı bunu aşamaz. */
    TeamBuilder courseQuota(Integer courseQuota);

    /** Lider dışındaki ilk üyelerden birini MEMBER rolüyle ekler. */
    TeamBuilder addMember(Long studentId);

    TeamBuilder addMember(Long studentId, String role);

    /** Kuralları denetler ve takımı üretir; kural bozuksa istisna fırlatır. */
    ProjectTeam build();
}
