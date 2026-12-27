package com.sanaltemsilcim.gorev3_interaction.request.dto;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.state.RequestState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** State nesnesinin "buradan nereye geçilebilir?" bilgisini dışarı açar. */
public class AllowedTransitionsResponse {
    private Long requestId;
    private RequestStatus current;
    private List<RequestStatus> allowed;
    private boolean finalState;

    public AllowedTransitionsResponse() {}

    public AllowedTransitionsResponse(
            Long requestId,
            RequestStatus current,
            List<RequestStatus> allowed,
            boolean finalState) {
        this.requestId = requestId;
        this.current = current;
        this.allowed = allowed;
        this.finalState = finalState;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public RequestStatus getCurrent() {
        return current;
    }

    public void setCurrent(RequestStatus current) {
        this.current = current;
    }

    public List<RequestStatus> getAllowed() {
        return allowed;
    }

    public void setAllowed(List<RequestStatus> allowed) {
        this.allowed = allowed;
    }

    public boolean isFinalState() {
        return finalState;
    }

    public void setFinalState(boolean finalState) {
        this.finalState = finalState;
    }

    public static AllowedTransitionsResponse of(Long requestId, RequestState state) {
        List<RequestStatus> allowed = new ArrayList<>(state.allowedTransitions());
        Collections.sort(allowed);
        return new AllowedTransitionsResponse(requestId, state.status(), allowed, state.isFinal());
    }
}
