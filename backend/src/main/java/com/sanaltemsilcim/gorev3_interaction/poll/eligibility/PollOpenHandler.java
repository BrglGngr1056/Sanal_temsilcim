package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import org.springframework.stereotype.Component;

/** 1. halka: anketin süresi dolmamış olmalı. */
@Component
public class PollOpenHandler extends AbstractPollEligibilityHandler {

    @Override
    // TASARIM KALIBI | Chain of Responsibility | Bu halka anketin oylamaya açık olup olmadığını
    // denetler.
    protected void check(VoteContext context) {
        if (!context.getPoll().isOpenForVoting(context.getNow())) {
            throw reject(EligibilityFailure.POLL_CLOSED, "Bu anket oylamaya kapalıdır.");
        }
    }
}
