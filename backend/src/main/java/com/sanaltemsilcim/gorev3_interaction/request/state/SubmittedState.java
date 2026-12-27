package com.sanaltemsilcim.gorev3_interaction.request.state;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;

import java.util.Set;

/** Talep iletildi; yalnızca incelemeye alınabilir. */
public final class SubmittedState implements RequestState {

    static final SubmittedState INSTANCE = new SubmittedState();

    private SubmittedState() {
    }

    @Override
    public RequestStatus status() {
        return RequestStatus.SUBMITTED;
    }

    @Override
    // TASARIM KALIBI | State | Gönderilen talep yalnızca incelemeye alınabilir.
    public Set<RequestStatus> allowedTransitions() {
        return Set.of(RequestStatus.IN_REVIEW);
    }
}
