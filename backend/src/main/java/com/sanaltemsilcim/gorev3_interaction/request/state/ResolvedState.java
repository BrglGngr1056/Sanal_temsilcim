package com.sanaltemsilcim.gorev3_interaction.request.state;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;

import java.util.Set;

/** Talep çözüldü; nihai durum, başka geçiş yoktur. */
public final class ResolvedState implements RequestState {

    static final ResolvedState INSTANCE = new ResolvedState();

    private ResolvedState() {
    }

    @Override
    public RequestStatus status() {
        return RequestStatus.RESOLVED;
    }

    @Override
    // TASARIM KALIBI | State | Çözülen talep son durumdadır ve geçiş listesi boştur.
    public Set<RequestStatus> allowedTransitions() {
        return Set.of();
    }
}
