package com.sanaltemsilcim.gorev3_interaction.request.dto;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatusHistory;

import org.springframework.beans.BeanUtils;

import java.time.Instant;

public class RequestStatusHistoryResponse {
    private Long id;
    private RequestStatus oldStatus;
    private RequestStatus newStatus;
    private Long changedBy;
    private Instant changedAt;

    public RequestStatusHistoryResponse() {}

    public RequestStatusHistoryResponse(
            Long id,
            RequestStatus oldStatus,
            RequestStatus newStatus,
            Long changedBy,
            Instant changedAt) {
        this.id = id;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RequestStatus getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(RequestStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public RequestStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(RequestStatus newStatus) {
        this.newStatus = newStatus;
    }

    public Long getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(Long changedBy) {
        this.changedBy = changedBy;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Instant changedAt) {
        this.changedAt = changedAt;
    }

    public static RequestStatusHistoryResponse from(RequestStatusHistory h) {
        RequestStatusHistoryResponse response = new RequestStatusHistoryResponse();
        BeanUtils.copyProperties(h, response);
        return response;
    }
}
