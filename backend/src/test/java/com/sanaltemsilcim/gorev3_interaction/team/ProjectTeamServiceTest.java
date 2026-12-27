package com.sanaltemsilcim.gorev3_interaction.team;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.team.builder.TeamDirector;
import com.sanaltemsilcim.gorev3_interaction.team.dto.AddTeamMemberRequest;
import com.sanaltemsilcim.gorev3_interaction.team.dto.CreateTeamRequest;
import com.sanaltemsilcim.gorev3_interaction.team.dto.TeamResponse;
import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;
import com.sanaltemsilcim.gorev3_interaction.team.repository.ProjectTeamRepository;
import com.sanaltemsilcim.gorev3_interaction.team.repository.TeamMemberRepository;
import com.sanaltemsilcim.gorev3_interaction.team.service.ProjectTeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectTeamServiceTest {

    @Mock ProjectTeamRepository teamRepository;
    @Mock TeamMemberRepository memberRepository;
    @Mock AcademicLookup academicLookup;

    ProjectTeamService service;

    @BeforeEach
    void setUp() {
        // TeamDirector durumsuz olduğu için taklit edilmez; gerçeği kullanılır.
        service = new ProjectTeamService(teamRepository, memberRepository, academicLookup, new TeamDirector());
    }

    private void studentIsEligible(Long studentId) {
        when(academicLookup.isActiveStudentOfCourse(studentId, 10L)).thenReturn(true);
        when(memberRepository.existsByAcilanDersIdAndStudentId(10L, studentId)).thenReturn(false);
    }

    private ProjectTeam existingTeam(int quota, Long... extraMembers) {
        ProjectTeam team = new ProjectTeam(10L, "Takım A", quota, 1L);
        for (Long id : extraMembers) {
            team.addMember(id, ProjectTeam.ROLE_MEMBER);
        }
        return team;
    }

    // ---------- createTeam ----------
    @Test
    void createTeam_buildsStandardTeam_andSaves() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.of(60));
        when(teamRepository.existsByAcilanDersIdAndNameIgnoreCase(10L, "Takım A")).thenReturn(false);
        studentIsEligible(1L);
        when(teamRepository.save(any(ProjectTeam.class))).thenAnswer(inv -> inv.getArgument(0));

        TeamResponse response = service.createTeam(new CreateTeamRequest(10L, " Takım A ", 1L, null, null));

        assertEquals(5, response.getQuota());
        assertEquals(1, response.getMemberCount());
        assertEquals(4, response.getRemainingSlots());
        assertFalse(response.isFull());
    }

    @Test
    void createTeam_withQuotaAndInitialMembers() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.of(60));
        when(teamRepository.existsByAcilanDersIdAndNameIgnoreCase(10L, "Takım A")).thenReturn(false);
        studentIsEligible(1L);
        studentIsEligible(2L);
        when(teamRepository.save(any(ProjectTeam.class))).thenAnswer(inv -> inv.getArgument(0));

        TeamResponse response = service.createTeam(new CreateTeamRequest(10L, "Takım A", 1L, 3, List.of(2L)));

        assertEquals(3, response.getQuota());
        assertEquals(2, response.getMemberCount());
    }

    @Test
    void createTeam_rejectsUnknownCourse() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.createTeam(new CreateTeamRequest(10L, "A", 1L, null, null)));
    }

    @Test
    void createTeam_rejectsDuplicateNameInSameCourse() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.of(60));
        when(teamRepository.existsByAcilanDersIdAndNameIgnoreCase(10L, "Takım A")).thenReturn(true);
        assertThrows(BadRequestException.class,
                () -> service.createTeam(new CreateTeamRequest(10L, "Takım A", 1L, null, null)));
        verify(teamRepository, never()).save(any());
    }

    @Test
    void createTeam_rejectsTeamQuotaAboveCourseQuota() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.of(3));
        when(teamRepository.existsByAcilanDersIdAndNameIgnoreCase(10L, "A")).thenReturn(false);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.createTeam(new CreateTeamRequest(10L, "A", 1L, 5, null)));
        assertEquals("TEAM_QUOTA_EXCEEDS_COURSE_QUOTA", ex.getCode());
    }

    @Test
    void createTeam_rejectsLeaderWhoIsNotActivelyEnrolled() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.of(60));
        when(teamRepository.existsByAcilanDersIdAndNameIgnoreCase(10L, "A")).thenReturn(false);
        when(academicLookup.isActiveStudentOfCourse(1L, 10L)).thenReturn(false);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.createTeam(new CreateTeamRequest(10L, "A", 1L, null, null)));
        assertEquals("NOT_ACTIVE_STUDENT", ex.getCode());
        verify(teamRepository, never()).save(any());
    }

    @Test
    void createTeam_rejectsLeaderAlreadyInAnotherTeamOfCourse() {
        when(academicLookup.findCourseQuota(10L)).thenReturn(Optional.of(60));
        when(teamRepository.existsByAcilanDersIdAndNameIgnoreCase(10L, "A")).thenReturn(false);
        when(academicLookup.isActiveStudentOfCourse(1L, 10L)).thenReturn(true);
        when(memberRepository.existsByAcilanDersIdAndStudentId(10L, 1L)).thenReturn(true);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.createTeam(new CreateTeamRequest(10L, "A", 1L, null, null)));
        assertEquals("ALREADY_IN_TEAM", ex.getCode());
    }

    // ---------- addMember ----------
    @Test
    void addMember_addsStudent_withDefaultRole() {
        ProjectTeam team = existingTeam(3);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        when(memberRepository.existsByTeamIdAndStudentId(1L, 2L)).thenReturn(false);
        studentIsEligible(2L);

        TeamResponse response = service.addMember(1L, new AddTeamMemberRequest(2L, null));

        assertEquals(2, response.getMemberCount());
        assertEquals(ProjectTeam.ROLE_MEMBER, response.getMembers().get(1).getRole());
        verify(teamRepository).flush();
    }

    @Test
    void addMember_rejectsWhenQuotaIsFull() {
        ProjectTeam team = existingTeam(2, 2L);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        when(memberRepository.existsByTeamIdAndStudentId(1L, 3L)).thenReturn(false);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.addMember(1L, new AddTeamMemberRequest(3L, null)));
        assertEquals("TEAM_QUOTA_FULL", ex.getCode());
        assertEquals(2, team.memberCount());
    }

    @Test
    void addMember_rejectsStudentAlreadyInThisTeam() {
        ProjectTeam team = existingTeam(5);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        when(memberRepository.existsByTeamIdAndStudentId(1L, 2L)).thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.addMember(1L, new AddTeamMemberRequest(2L, null)));
    }

    @Test
    void addMember_rejectsLeaderRole() {
        ProjectTeam team = existingTeam(5);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        when(memberRepository.existsByTeamIdAndStudentId(1L, 2L)).thenReturn(false);
        assertThrows(BadRequestException.class, () -> service.addMember(1L, new AddTeamMemberRequest(2L, "LEADER")));
    }

    @Test
    void addMember_rejectsStudentFromAnotherTeamOfSameCourse() {
        ProjectTeam team = existingTeam(5);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        when(memberRepository.existsByTeamIdAndStudentId(1L, 2L)).thenReturn(false);
        when(academicLookup.isActiveStudentOfCourse(2L, 10L)).thenReturn(true);
        when(memberRepository.existsByAcilanDersIdAndStudentId(10L, 2L)).thenReturn(true);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.addMember(1L, new AddTeamMemberRequest(2L, null)));
        assertEquals("ALREADY_IN_TEAM", ex.getCode());
    }

    // ---------- removeMember / delete / quota ----------
    @Test
    void removeMember_rejectsLeader() {
        ProjectTeam team = existingTeam(5, 2L);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        assertThrows(BadRequestException.class, () -> service.removeMember(1L, 1L));
    }

    @Test
    void removeMember_throwsNotFound_whenNotMember() {
        ProjectTeam team = existingTeam(5);
        when(teamRepository.findForUpdate(1L)).thenReturn(Optional.of(team));
        when(memberRepository.findByTeamIdAndStudentId(1L, 9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.removeMember(1L, 9L));
    }

    @Test
    void getQuota_reportsRemainingSlots() {
        ProjectTeam team = existingTeam(4, 2L);
        when(teamRepository.findWithMembersById(1L)).thenReturn(Optional.of(team));
        var quota = service.getQuota(1L);
        assertEquals(4, quota.getQuota());
        assertEquals(2, quota.getMemberCount());
        assertEquals(2, quota.getRemainingSlots());
        assertFalse(quota.isFull());
    }

    @Test
    void deleteTeam_throwsNotFound_whenMissing() {
        when(teamRepository.findForUpdate(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deleteTeam(7L));
    }
}
