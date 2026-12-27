package com.sanaltemsilcim.gorev3_interaction.team;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.team.builder.StandardTeamBuilder;
import com.sanaltemsilcim.gorev3_interaction.team.builder.TeamBuilder;
import com.sanaltemsilcim.gorev3_interaction.team.builder.TeamDirector;
import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Builder Pattern: kontenjan ve üye kuralları build() içinde denetlenir. */
class ProjectTeamBuilderTest {

    private TeamBuilder validBuilder() {
        return new StandardTeamBuilder().course(10L).name("Takım A").leader(1L).courseQuota(60);
    }

    @Test
    void build_createsTeamWithLeaderAndDefaultQuota() {
        ProjectTeam team = validBuilder().build();

        assertEquals(ProjectTeam.DEFAULT_QUOTA, team.getQuota());
        assertEquals(1, team.memberCount());
        assertEquals(ProjectTeam.ROLE_LEADER, team.getMembers().get(0).getRole());
        assertEquals(10L, team.getMembers().get(0).getAcilanDersId());
        assertFalse(team.isFull());
        assertEquals(4, team.remainingSlots());
    }

    @Test
    void build_trimsName() {
        assertEquals("Takım A", validBuilder().name("  Takım A  ").build().getName());
    }

    @Test
    void build_addsInitialMembers_withMemberRole() {
        ProjectTeam team = validBuilder().quota(4).addMember(2L).addMember(3L, "Backend").build();

        assertEquals(3, team.memberCount());
        assertTrue(team.hasMember(2L));
        assertEquals("Backend", team.getMembers().get(2).getRole());
        assertEquals(1, team.remainingSlots());
    }

    @Test
    void build_rejectsQuotaBelowMinimum() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> validBuilder().quota(1).build());
        assertEquals("INVALID_TEAM_QUOTA", ex.getCode());
    }

    @Test
    void build_rejectsQuotaAboveMaximum() {
        assertThrows(BusinessRuleException.class, () -> validBuilder().quota(9).build());
    }

    @Test
    void build_rejectsQuotaLargerThanCourseQuota() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> validBuilder().courseQuota(3).quota(5).build());
        assertEquals("TEAM_QUOTA_EXCEEDS_COURSE_QUOTA", ex.getCode());
    }

    @Test
    void build_rejectsMoreMembersThanQuota() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> validBuilder().quota(2).addMember(2L).addMember(3L).build());
        assertEquals("TEAM_QUOTA_FULL", ex.getCode());
    }

    @Test
    void build_acceptsExactlyFullTeam() {
        ProjectTeam team = validBuilder().quota(2).addMember(2L).build();
        assertTrue(team.isFull());
        assertEquals(0, team.remainingSlots());
    }

    @Test
    void build_rejectsDuplicateMember() {
        assertThrows(BadRequestException.class, () -> validBuilder().addMember(2L).addMember(2L).build());
    }

    @Test
    void build_rejectsLeaderListedAgainAsMember() {
        assertThrows(BadRequestException.class, () -> validBuilder().addMember(1L).build());
    }

    @Test
    void build_rejectsSecondLeaderRole() {
        assertThrows(BadRequestException.class, () -> validBuilder().addMember(2L, "leader").build());
    }

    @Test
    void build_rejectsBlankName() {
        assertThrows(BadRequestException.class, () -> validBuilder().name("   ").build());
    }

    @Test
    void build_rejectsTooLongName() {
        assertThrows(BadRequestException.class, () -> validBuilder().name("x".repeat(151)).build());
    }

    @Test
    void build_rejectsMissingCourseOrLeader() {
        assertThrows(BadRequestException.class, () -> new StandardTeamBuilder().name("A").leader(1L).build());
        assertThrows(BadRequestException.class, () -> new StandardTeamBuilder().course(10L).name("A").build());
    }

    @Test
    void director_standardTeam_usesDefaultQuota_orCourseQuotaIfSmaller() {
        TeamDirector director = new TeamDirector();
        assertEquals(5, director.buildStandardTeam(10L, "A", 1L, 60).getQuota());
        assertEquals(3, director.buildStandardTeam(10L, "A", 1L, 3).getQuota());
    }

    @Test
    void director_customTeam_appliesQuotaAndMembers() {
        ProjectTeam team = new TeamDirector().buildCustomTeam(10L, "A", 1L, 4, List.of(2L, 3L), 60);
        assertEquals(4, team.getQuota());
        assertEquals(3, team.memberCount());
    }
}
