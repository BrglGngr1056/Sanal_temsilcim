package com.sanaltemsilcim.gorev3_interaction.request.state;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;

import java.util.Set;

/** Talep inceleniyor; yalnızca çözüme kavuşturulabilir. */
public final class InReviewState implements RequestState {

    static final InReviewState INSTANCE = new InReviewState();

    private InReviewState() {
    }

    @Override
    public RequestStatus status() {
        return RequestStatus.IN_REVIEW;
    }

    @Override
    // TASARIM KALIBI | State | İncelemedeki talep çözüldü durumuna geçirilebilir.
    public Set<RequestStatus> allowedTransitions() {
        return Set.of(RequestStatus.RESOLVED);
    }
}
