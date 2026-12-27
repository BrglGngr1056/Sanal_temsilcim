package com.sanaltemsilcim.gorev3_interaction.request;

import com.sanaltemsilcim.gorev3_interaction.common.BadRequestException;
import com.sanaltemsilcim.gorev3_interaction.common.BusinessRuleException;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestType;
import com.sanaltemsilcim.gorev3_interaction.request.entity.StudentRequest;
import com.sanaltemsilcim.gorev3_interaction.request.state.RequestState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RequestStateTest {

    private StudentRequest newRequest() {
        return new StudentRequest(10L, 1L, RequestType.REQUEST, "Konu", "Açıklama");
    }

    @Test
    void newRequest_startsAsSubmitted() {
        assertEquals(RequestStatus.SUBMITTED, newRequest().getStatus());
    }

    @Test
    void happyPath_submittedToInReviewToResolved() {
        StudentRequest request = newRequest();

        assertEquals(RequestStatus.SUBMITTED, request.changeStatus(RequestStatus.IN_REVIEW));
        assertEquals(RequestStatus.IN_REVIEW, request.getStatus());

        assertEquals(RequestStatus.IN_REVIEW, request.changeStatus(RequestStatus.RESOLVED));
        assertEquals(RequestStatus.RESOLVED, request.getStatus());
    }

    @Test
    void cannotSkipReview() {
        StudentRequest request = newRequest();
        assertThrows(BadRequestException.class, () -> request.changeStatus(RequestStatus.RESOLVED));
        assertEquals(RequestStatus.SUBMITTED, request.getStatus());
    }

    @Test
    void resolvedIsFinal() {
        assertTrue(RequestState.of(RequestStatus.RESOLVED).isFinal());
        assertThrows(BadRequestException.class,
                () -> RequestState.of(RequestStatus.RESOLVED).transitionTo(RequestStatus.IN_REVIEW));
        assertThrows(BadRequestException.class,
                () -> RequestState.of(RequestStatus.RESOLVED).transitionTo(RequestStatus.SUBMITTED));
    }

    @Test
    void allowedTransitions_ofEachState() {
        assertEquals(Set.of(RequestStatus.IN_REVIEW), RequestState.of(RequestStatus.SUBMITTED).allowedTransitions());
        assertEquals(Set.of(RequestStatus.RESOLVED), RequestState.of(RequestStatus.IN_REVIEW).allowedTransitions());
        assertEquals(Set.of(), RequestState.of(RequestStatus.RESOLVED).allowedTransitions());
    }

    @Test
    void invalidTransition_carriesMachineReadableCode() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> RequestState.of(RequestStatus.SUBMITTED).transitionTo(RequestStatus.RESOLVED));
        assertEquals("INVALID_STATE_TRANSITION", ex.getCode());
    }

    @ParameterizedTest
    @CsvSource({
            "SUBMITTED,IN_REVIEW,true",
            "SUBMITTED,RESOLVED,false",
            "SUBMITTED,SUBMITTED,false",
            "IN_REVIEW,RESOLVED,true",
            "IN_REVIEW,SUBMITTED,false",
            "IN_REVIEW,IN_REVIEW,false",
            "RESOLVED,SUBMITTED,false",
            "RESOLVED,IN_REVIEW,false",
            "RESOLVED,RESOLVED,false"
    })
    void canTransitionTo_matrix(RequestStatus from, RequestStatus to, boolean expected) {
        assertEquals(expected, RequestState.of(from).canTransitionTo(to));
    }

    @Test
    void of_returnsSameInstance_forSameStatus() {
        assertSame(RequestState.of(RequestStatus.IN_REVIEW), RequestState.of(RequestStatus.IN_REVIEW));
    }
}
