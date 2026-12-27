package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

/** Zincirin hangi halkada reddettiğini belirten makine okunur kod. */
public enum EligibilityFailure {
    POLL_CLOSED,
    NOT_ACTIVE_STUDENT,
    INVALID_OPTION,
    ALREADY_VOTED
}
