package com.sanaltemsilcim.gorev3_interaction.team.service;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.team.builder.TeamDirector;
import com.sanaltemsilcim.gorev3_interaction.team.dto.AddTeamMemberRequest;
import com.sanaltemsilcim.gorev3_interaction.team.dto.CreateTeamRequest;
import com.sanaltemsilcim.gorev3_interaction.team.dto.TeamQuotaResponse;
import com.sanaltemsilcim.gorev3_interaction.team.dto.TeamResponse;
import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;
import com.sanaltemsilcim.gorev3_interaction.team.entity.TeamMember;
import com.sanaltemsilcim.gorev3_interaction.team.repository.ProjectTeamRepository;
import com.sanaltemsilcim.gorev3_interaction.team.repository.TeamMemberRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectTeamService {

    private final ProjectTeamRepository teamRepository;
    private final TeamMemberRepository memberRepository;
    private final AcademicLookup academicLookup;
    private final TeamDirector teamDirector;

    /**
     * Yeni takım kurar. Sıra: 1) ders ve ders kontenjanı sorgulanır, 2) takım adı benzersizliği
     * denetlenir, 3) Builder ile kontenjan/üye kuralları doğrulanıp takım üretilir, 4) lider ve ilk
     * üyelerin derse AKTİF kayıtlı ve başka takımda olmadığı doğrulanır, 5) kaydedilir.
     */
    @Transactional
    public TeamResponse createTeam(CreateTeamRequest request) {
        Long courseId = request.getAcilanDersId();
        Integer courseQuota = academicLookup.findCourseQuota(courseId).orElse(null);
        if (courseQuota == null) {
            throw new ResourceNotFoundException("Açılan ders", courseId);
        }

        String name = request.getName().trim();
        if (teamRepository.existsByAcilanDersIdAndNameIgnoreCase(courseId, name)) {
            throw new BadRequestException(
                    "Bu derste bu isimde bir proje takımı zaten mevcut: " + name);
        }

        List<Long> memberIds = request.getMemberIds();
        if (memberIds == null) {
            memberIds = new ArrayList<>();
        }
        // TASARIM KALIBI | Builder | Servis takımın kuruluşunu TeamDirector üzerinden uygun Builder
        // akışına bırakır.
        ProjectTeam team;
        if (request.getQuota() == null && memberIds.isEmpty()) {
            team =
                    teamDirector.buildStandardTeam(
                            courseId, name, request.getLeaderId(), courseQuota);
        } else {
            team =
                    teamDirector.buildCustomTeam(
                            courseId,
                            name,
                            request.getLeaderId(),
                            request.getQuota(),
                            memberIds,
                            courseQuota);
        }
        verifyEligibleStudent(courseId, request.getLeaderId());
        for (Long studentId : memberIds) {
            verifyEligibleStudent(courseId, studentId);
        }

        ProjectTeam saved = teamRepository.save(team);
        log.info(
                "Proje takımı oluşturuldu: id={}, leaderId={}, quota={}",
                saved.getId(),
                saved.getLeaderId(),
                saved.getQuota());
        return TeamResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public TeamResponse getTeam(Long teamId) {
        return TeamResponse.from(findTeam(teamId));
    }

    /**
     * İki filtre de isteğe bağlıdır: studentId (üyesi olduğu takımlar), acilanDersId (dersin
     * takımları).
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> listTeams(Long studentId, Long acilanDersId) {
        List<ProjectTeam> teams;
        if (studentId != null) {
            teams = teamRepository.findAllByMemberStudentId(studentId);
        } else if (acilanDersId != null) {
            teams = teamRepository.findByAcilanDersIdOrderByCreatedAtDesc(acilanDersId);
        } else {
            teams = teamRepository.findAllByOrderByCreatedAtDesc();
        }
        List<TeamResponse> responses = new ArrayList<>();
        for (ProjectTeam team : teams) {
            if (acilanDersId == null || team.getAcilanDersId().equals(acilanDersId)) {
                responses.add(TeamResponse.from(team));
            }
        }
        return responses;
    }

    /** Takıma yeni üye alınabilir mi? Kontenjan, üye sayısı ve kalan yer. */
    @Transactional(readOnly = true)
    public TeamQuotaResponse getQuota(Long teamId) {
        return TeamQuotaResponse.from(findTeam(teamId));
    }

    @Transactional
    public TeamResponse addMember(Long teamId, AddTeamMemberRequest request) {
        ProjectTeam team = lockTeam(teamId);
        Long studentId = request.getStudentId();

        if (memberRepository.existsByTeamIdAndStudentId(teamId, studentId)) {
            throw new BadRequestException("Öğrenci bu takımın zaten üyesi.");
        }
        if (team.isFull()) {
            throw new BusinessRuleException(
                    "TEAM_QUOTA_FULL",
                    "Takım kontenjanı doldu (kontenjan: %d, üye: %d)."
                            .formatted(team.getQuota(), team.memberCount()));
        }

        String role = request.getRole();
        if (role == null || role.isBlank()) {
            role = ProjectTeam.ROLE_MEMBER;
        } else {
            role = role.trim();
        }
        if (ProjectTeam.ROLE_LEADER.equalsIgnoreCase(role)) {
            throw new BadRequestException(
                    "Takım lideri yalnızca takım oluşturulurken belirlenebilir.");
        }

        verifyEligibleStudent(team.getAcilanDersId(), studentId);

        team.addMember(studentId, role);
        teamRepository.flush();
        log.info("Takıma üye eklendi: teamId={}, studentId={}", teamId, studentId);
        return TeamResponse.from(team);
    }

    @Transactional
    public TeamResponse removeMember(Long teamId, Long studentId) {
        ProjectTeam team = lockTeam(teamId);

        if (team.getLeaderId().equals(studentId)) {
            throw new BadRequestException("Takım lideri takımdan çıkarılamaz.");
        }
        TeamMember member =
                memberRepository.findByTeamIdAndStudentId(teamId, studentId).orElse(null);
        if (member == null) {
            throw new ResourceNotFoundException(
                    "Takım üyesi bulunamadı (teamId=%d, studentId=%d)"
                            .formatted(teamId, studentId));
        }

        team.removeMember(member);
        log.info("Takımdan üye çıkarıldı: teamId={}, studentId={}", teamId, studentId);
        return TeamResponse.from(team);
    }

    @Transactional
    public void deleteTeam(Long teamId) {
        ProjectTeam team = lockTeam(teamId);
        teamRepository.delete(team);
        log.info("Proje takımı silindi: id={}", teamId);
    }

    /** Öğrenci derse aktif kayıtlı olmalı ve aynı derste başka bir takımda bulunmamalı. */
    private void verifyEligibleStudent(Long acilanDersId, Long studentId) {
        if (!academicLookup.isActiveStudentOfCourse(studentId, acilanDersId)) {
            throw new BusinessRuleException(
                    "NOT_ACTIVE_STUDENT",
                    "Öğrenci bu derse aktif kayıtlı değil (studentId=%d).".formatted(studentId));
        }
        if (memberRepository.existsByAcilanDersIdAndStudentId(acilanDersId, studentId)) {
            throw new BusinessRuleException(
                    "ALREADY_IN_TEAM",
                    "Öğrenci bu derste zaten bir takımın üyesi (studentId=%d)."
                            .formatted(studentId));
        }
    }

    private ProjectTeam lockTeam(Long teamId) {
        ProjectTeam projectTeam = teamRepository.findForUpdate(teamId).orElse(null);
        if (projectTeam == null) {
            throw new ResourceNotFoundException("Proje takımı", teamId);
        }
        return projectTeam;
    }

    private ProjectTeam findTeam(Long teamId) {
        ProjectTeam projectTeam = teamRepository.findWithMembersById(teamId).orElse(null);
        if (projectTeam == null) {
            throw new ResourceNotFoundException("Proje takımı", teamId);
        }
        return projectTeam;
    }
}
