package com.sanaltemsilcim.gorev3_interaction.poll.dto;

import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.EligibilityFailure;

/**
 * "Bu kullanıcı ankete alınır mı?" sorgusunun cevabı. eligible=true ise reasonCode ve message
 * null'dır (Jackson non_null).
 */
public class EligibilityResponse {
    private boolean eligible;
    private EligibilityFailure reasonCode;
    private String message;

    public EligibilityResponse() {}

    public EligibilityResponse(boolean eligible, EligibilityFailure reasonCode, String message) {
        this.eligible = eligible;
        this.reasonCode = reasonCode;
        this.message = message;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public EligibilityFailure getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(EligibilityFailure reasonCode) {
        this.reasonCode = reasonCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static EligibilityResponse createEligible() {
        return new EligibilityResponse(true, null, null);
    }

    public static EligibilityResponse rejected(EligibilityFailure reasonCode, String message) {
        return new EligibilityResponse(false, reasonCode, message);
    }
}
