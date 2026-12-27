package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;

/** Bir kullanıcı ankete alınmadığında (oy veremediğinde) fırlatılır; HTTP 422 döner. */
public class PollEligibilityException extends BusinessRuleException {

    private final EligibilityFailure failure;

    public PollEligibilityException(EligibilityFailure failure, String message) {
        super(failure.name(), message);
        this.failure = failure;
    }

    public EligibilityFailure getFailure() {
        return failure;
    }
}
