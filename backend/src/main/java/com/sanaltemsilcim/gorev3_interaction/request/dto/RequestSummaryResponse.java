package com.sanaltemsilcim.gorev3_interaction.request.dto;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;

import java.util.Map;

/** Bir dersteki taleplerin duruma göre sayıları. */
public class RequestSummaryResponse {
    private Long acilanDersId;
    private long total;
    private Map<RequestStatus, Long> byStatus;

    public RequestSummaryResponse() {}

    public RequestSummaryResponse(
            Long acilanDersId, long total, Map<RequestStatus, Long> byStatus) {
        this.acilanDersId = acilanDersId;
        this.total = total;
        this.byStatus = byStatus;
    }

    public Long getAcilanDersId() {
        return acilanDersId;
    }

    public void setAcilanDersId(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public Map<RequestStatus, Long> getByStatus() {
        return byStatus;
    }

    public void setByStatus(Map<RequestStatus, Long> byStatus) {
        this.byStatus = byStatus;
    }
}
