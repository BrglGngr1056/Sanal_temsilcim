package com.sanaltemsilcim.gorev3_interaction.request.state;

import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;

import java.util.Set;

/**
 * State Pattern: bir talebin içinde bulunduğu durumun hangi durumlara geçebileceğini kendi içinde
 * bilen davranış sözleşmesi.
 *
 * <p>Yeni bir durum eklemek için yalnızca yeni bir {@code RequestState} implementasyonu yazmak ve
 * {@link #of(RequestStatus)} fabrikasına eklemek yeterlidir (Open/Closed).
 */
public interface RequestState {

    /** Bu state nesnesinin temsil ettiği enum değeri. */
    RequestStatus status();

    /** Bu durumdan geçilebilecek hedef durumlar. */
    Set<RequestStatus> allowedTransitions();

    /** Hedef duruma geçişe izin var mı? (ilk dökümandaki canTransitionTo sözleşmesi) */
    default boolean canTransitionTo(RequestStatus target) {
        return allowedTransitions().contains(target);
    }

    /**
     * Geçişi uygular: izinliyse hedef state'i döndürür, değilse BusinessRuleException (422)
     * fırlatır.
     */
    default RequestState transitionTo(RequestStatus target) {
        if (!canTransitionTo(target)) {
            throw new BusinessRuleException(
                    "INVALID_STATE_TRANSITION",
                    "Geçersiz durum geçişi: %s -> %s".formatted(status(), target));
        }
        return of(target);
    }

    /** Hiçbir yere geçilemiyorsa nihai durumdur. */
    default boolean isFinal() {
        return allowedTransitions().isEmpty();
    }

    /** Fabrika: enum değerine karşılık gelen (tekil) state nesnesi. */
    static RequestState of(RequestStatus status) {
        switch (status) {
            case SUBMITTED:
                return SubmittedState.INSTANCE;
            case IN_REVIEW:
                return InReviewState.INSTANCE;
            case RESOLVED:
                return ResolvedState.INSTANCE;
            default:
                throw new IllegalArgumentException("Geçersiz talep durumu.");
        }
    }
}
