package com.sanaltemsilcim.gorev3_interaction.poll.dto;

import jakarta.validation.constraints.NotNull;

public class VoteRequest {
    @NotNull(message = "optionId zorunludur")
    private Long optionId;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long voterId;

    public VoteRequest() {}

    public VoteRequest(Long optionId, Long voterId) {
        this.optionId = optionId;
        this.voterId = voterId;
    }

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public Long getVoterId() {
        return voterId;
    }

    public void setVoterId(Long voterId) {
        this.voterId = voterId;
    }
}
