package com.sanaltemsilcim.gorev3_interaction.poll;

import com.sanaltemsilcim.gorev3_interaction.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev3_interaction.poll.controller.PollController;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.EligibilityResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.EligibilityFailure;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.PollEligibilityException;
import com.sanaltemsilcim.gorev3_interaction.poll.service.PollService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PollController.class)
class PollControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean PollService pollService;

    @Test
    void vote_returns201_whenValid() throws Exception {
        mockMvc.perform(post("/api/v1/polls/1/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionId\":5,\"voterId\":42}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void vote_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/polls/1/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"voterId\":42}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.optionId").exists());
    }

    @Test
    void vote_returns422_withReasonCode_whenChainRejects() throws Exception {
        doThrow(new PollEligibilityException(EligibilityFailure.ALREADY_VOTED, "Bu ankette zaten oy kullandınız."))
                .when(pollService).vote(eq(1L), any());

        mockMvc.perform(post("/api/v1/polls/1/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionId\":5,\"voterId\":42}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.data.code").value("ALREADY_VOTED"));
    }

    @Test
    void vote_returns404_whenPollMissing() throws Exception {
        doThrow(new ResourceNotFoundException("Anket", 99L)).when(pollService).vote(eq(99L), any());

        mockMvc.perform(post("/api/v1/polls/99/votes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionId\":5,\"voterId\":42}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void eligibility_returnsReason_whenRejected() throws Exception {
        when(pollService.checkEligibility(1L, 42L, null)).thenReturn(
                EligibilityResponse.rejected(EligibilityFailure.NOT_ACTIVE_STUDENT, "Kayıtlı değilsiniz"));

        mockMvc.perform(get("/api/v1/polls/1/eligibility").param("voterId", "42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.eligible").value(false))
                .andExpect(jsonPath("$.data.reasonCode").value("NOT_ACTIVE_STUDENT"));
    }

    @Test
    void create_returns400_whenFewerThanTwoOptions() throws Exception {
        mockMvc.perform(post("/api/v1/polls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"acilanDersId":1,"question":"Soru?","createdBy":1,
                                 "expiresAt":"2099-01-01T00:00:00Z","options":["Tek"]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.options").exists());
    }
}
