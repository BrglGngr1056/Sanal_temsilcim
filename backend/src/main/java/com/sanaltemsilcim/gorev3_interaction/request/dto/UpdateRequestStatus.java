package com.sanaltemsilcim.gorev3_interaction.request.dto;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;

import jakarta.validation.constraints.NotNull;

public class UpdateRequestStatus {
    @NotNull(message = "Hedef durum zorunludur")
    private RequestStatus status;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long reviewerId;

    public UpdateRequestStatus() {}

    public UpdateRequestStatus(RequestStatus status, Long reviewerId) {
        this.status = status;
        this.reviewerId = reviewerId;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }
}
