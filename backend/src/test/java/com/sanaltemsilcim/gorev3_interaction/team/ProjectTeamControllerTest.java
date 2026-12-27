package com.sanaltemsilcim.gorev3_interaction.team;

import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.team.controller.ProjectTeamController;
import com.sanaltemsilcim.gorev3_interaction.team.dto.TeamQuotaResponse;
import com.sanaltemsilcim.gorev3_interaction.team.service.ProjectTeamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectTeamController.class)
class ProjectTeamControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean ProjectTeamService teamService;

    @Test
    void create_returns400_whenNameBlank() throws Exception {
        mockMvc.perform(post("/api/v1/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acilanDersId\":1,\"name\":\" \",\"leaderId\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.name").exists());
    }

    @Test
    void create_returns400_whenQuotaOutOfRange() throws Exception {
        mockMvc.perform(post("/api/v1/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acilanDersId\":1,\"name\":\"A\",\"leaderId\":2,\"quota\":9}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.quota").exists());
    }

    @Test
    void addMember_returns422_whenQuotaFull() throws Exception {
        when(teamService.addMember(any(), any()))
                .thenThrow(new BusinessRuleException("TEAM_QUOTA_FULL", "Takım kontenjanı doldu"));

        mockMvc.perform(post("/api/v1/teams/1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":3}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.data.code").value("TEAM_QUOTA_FULL"));
    }

    @Test
    void quota_returnsRemainingSlots() throws Exception {
        when(teamService.getQuota(1L)).thenReturn(new TeamQuotaResponse(1L, 5, 3, 2, false));

        mockMvc.perform(get("/api/v1/teams/1/quota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.remainingSlots").value(2))
                .andExpect(jsonPath("$.data.full").value(false));
    }
}
