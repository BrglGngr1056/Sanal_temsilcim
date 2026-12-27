package com.sanaltemsilcim.gorev3_interaction.team.controller;

import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev3_interaction.common.ApiResponse;
import com.sanaltemsilcim.gorev3_interaction.team.dto.AddTeamMemberRequest;
import com.sanaltemsilcim.gorev3_interaction.team.dto.CreateTeamRequest;
import com.sanaltemsilcim.gorev3_interaction.team.dto.TeamQuotaResponse;
import com.sanaltemsilcim.gorev3_interaction.team.dto.TeamResponse;
import com.sanaltemsilcim.gorev3_interaction.team.service.ProjectTeamService;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/teams")
@RequiredArgsConstructor
public class ProjectTeamController {

    private final ProjectTeamService teamService;
    private final AcademicAccess access;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TeamResponse> create(@Valid @RequestBody CreateTeamRequest request) {
        access.requireStudent(request.getAcilanDersId());
        return ApiResponse.success(
                "Takım oluşturuldu",
                teamService.createTeam(
                        new CreateTeamRequest(
                                request.getAcilanDersId(),
                                request.getName(),
                                access.userId(),
                                request.getQuota(),
                                request.getMemberIds())));
    }

    @GetMapping
    public ApiResponse<List<TeamResponse>> list(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long acilanDersId) {
        if (acilanDersId != null) access.requireRead(acilanDersId);
        if (studentId != null
                && studentId != access.userId()
                && !access.role("ADMIN")
                && (acilanDersId == null || !access.manages(acilanDersId)))
            throw ApiProblem.forbidden();
        List<TeamResponse> visibleTeams = new ArrayList<>();
        for (TeamResponse team : teamService.listTeams(studentId, acilanDersId)) {
            if (access.reads(team.getAcilanDersId())) {
                visibleTeams.add(team);
            }
        }
        return ApiResponse.success(visibleTeams);
    }

    @GetMapping("/{id}")
    public ApiResponse<TeamResponse> get(@PathVariable Long id) {
        TeamResponse team = teamService.getTeam(id);
        access.requireRead(team.getAcilanDersId());
        return ApiResponse.success(team);
    }

    @GetMapping("/{id}/quota")
    public ApiResponse<TeamQuotaResponse> quota(@PathVariable Long id) {
        access.requireRead(teamService.getTeam(id).getAcilanDersId());
        return ApiResponse.success(teamService.getQuota(id));
    }

    @PostMapping("/{id}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TeamResponse> addMember(
            @PathVariable Long id, @Valid @RequestBody AddTeamMemberRequest request) {
        manage(id);
        return ApiResponse.success("Üye eklendi", teamService.addMember(id, request));
    }

    @DeleteMapping("/{id}/members/{studentId}")
    public ApiResponse<TeamResponse> removeMember(
            @PathVariable Long id, @PathVariable Long studentId) {
        if (studentId != access.userId()) manage(id);
        else access.requireRead(teamService.getTeam(id).getAcilanDersId());
        return ApiResponse.success("Üye çıkarıldı", teamService.removeMember(id, studentId));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        manage(id);
        teamService.deleteTeam(id);
        return ApiResponse.success("Takım silindi", null);
    }

    private void manage(long id) {
        TeamResponse team = teamService.getTeam(id);
        if (!access.manages(team.getAcilanDersId())
                && !(team.getLeaderId() == access.userId()
                        && access.enrolled(team.getAcilanDersId(), access.userId())))
            throw ApiProblem.forbidden();
    }
}
