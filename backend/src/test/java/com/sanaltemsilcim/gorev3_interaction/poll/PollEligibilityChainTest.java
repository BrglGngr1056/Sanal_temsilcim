package com.sanaltemsilcim.gorev3_interaction.poll;

import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;
import com.sanaltemsilcim.gorev3_interaction.poll.dto.EligibilityResponse;
import com.sanaltemsilcim.gorev3_interaction.poll.eligibility.*;
import com.sanaltemsilcim.gorev3_interaction.poll.entity.Poll;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollOptionRepository;
import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollVoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Chain of Responsibility: her halkanın tek başına ve zincirin bütün olarak davranışı. */
@ExtendWith(MockitoExtension.class)
class PollEligibilityChainTest {

    private static final Long POLL_ID = 1L;
    private static final Long COURSE_ID = 10L;
    private static final Long VOTER_ID = 42L;
    private static final Long OPTION_ID = 5L;

    @Mock AcademicLookup academicLookup;
    @Mock PollOptionRepository optionRepository;
    @Mock PollVoteRepository voteRepository;

    PollEligibilityChain chain;
    Poll openPoll;

    @BeforeEach
    void setUp() {
        chain = new PollEligibilityChain(
                new PollOpenHandler(),
                new ActiveStudentHandler(academicLookup),
                new OptionBelongsToPollHandler(optionRepository),
                new DuplicateVoteHandler(voteRepository));
        openPoll = new Poll(COURSE_ID, "Soru?", null, 1L, Instant.now().plus(1, ChronoUnit.DAYS));
        ReflectionTestUtils.setField(openPoll, "id", POLL_ID);
    }

    private VoteContext ctx(Poll poll, Long optionId) {
        return new VoteContext(poll, optionId, VOTER_ID, Instant.now());
    }

    private void allConditionsOk() {
        when(academicLookup.isActiveStudentOfCourse(VOTER_ID, COURSE_ID)).thenReturn(true);
        when(optionRepository.existsByIdAndPollId(OPTION_ID, POLL_ID)).thenReturn(true);
        when(voteRepository.existsByPollIdAndVoterId(POLL_ID, VOTER_ID)).thenReturn(false);
    }

    @Test
    void allConditionsMet_passes() {
        allConditionsOk();
        assertDoesNotThrow(() -> chain.verify(ctx(openPoll, OPTION_ID)));
    }

    @Test
    void closedPoll_isRejected_andLaterHandlersAreNeverCalled() {
        openPoll.close();
        PollEligibilityException ex = assertThrows(PollEligibilityException.class,
                () -> chain.verify(ctx(openPoll, OPTION_ID)));
        assertEquals(EligibilityFailure.POLL_CLOSED, ex.getFailure());
        verifyNoInteractions(academicLookup, optionRepository, voteRepository);
    }

    @Test
    void notEnrolledStudent_isRejected() {
        when(academicLookup.isActiveStudentOfCourse(VOTER_ID, COURSE_ID)).thenReturn(false);
        PollEligibilityException ex = assertThrows(PollEligibilityException.class,
                () -> chain.verify(ctx(openPoll, OPTION_ID)));
        assertEquals(EligibilityFailure.NOT_ACTIVE_STUDENT, ex.getFailure());
        verifyNoInteractions(optionRepository, voteRepository);
    }

    @Test
    void optionOfAnotherPoll_isRejected() {
        when(academicLookup.isActiveStudentOfCourse(VOTER_ID, COURSE_ID)).thenReturn(true);
        when(optionRepository.existsByIdAndPollId(OPTION_ID, POLL_ID)).thenReturn(false);
        PollEligibilityException ex = assertThrows(PollEligibilityException.class,
                () -> chain.verify(ctx(openPoll, OPTION_ID)));
        assertEquals(EligibilityFailure.INVALID_OPTION, ex.getFailure());
        verifyNoInteractions(voteRepository);
    }

    @Test
    void secondVote_isRejected() {
        allConditionsOk();
        when(voteRepository.existsByPollIdAndVoterId(POLL_ID, VOTER_ID)).thenReturn(true);
        PollEligibilityException ex = assertThrows(PollEligibilityException.class,
                () -> chain.verify(ctx(openPoll, OPTION_ID)));
        assertEquals(EligibilityFailure.ALREADY_VOTED, ex.getFailure());
    }

    @Test
    void nullOption_skipsOptionHandler_butStillChecksOtherRules() {
        when(academicLookup.isActiveStudentOfCourse(VOTER_ID, COURSE_ID)).thenReturn(true);
        when(voteRepository.existsByPollIdAndVoterId(POLL_ID, VOTER_ID)).thenReturn(false);
        assertDoesNotThrow(() -> chain.verify(ctx(openPoll, null)));
        verifyNoInteractions(optionRepository);
    }

    @Test
    void evaluate_returnsEligible_whenAllPass() {
        allConditionsOk();
        EligibilityResponse response = chain.evaluate(ctx(openPoll, OPTION_ID));
        assertTrue(response.isEligible());
        assertNull(response.getReasonCode());
    }

    @Test
    void evaluate_returnsReason_insteadOfThrowing() {
        when(academicLookup.isActiveStudentOfCourse(VOTER_ID, COURSE_ID)).thenReturn(false);
        EligibilityResponse response = chain.evaluate(ctx(openPoll, OPTION_ID));
        assertFalse(response.isEligible());
        assertEquals(EligibilityFailure.NOT_ACTIVE_STUDENT, response.getReasonCode());
        assertNotNull(response.getMessage());
    }

    @Test
    void handlerOrderIsFixed_closedBeatsNotEnrolled() {
        // Anket kapalı VE öğrenci kayıtsız: ilk halka (süre) devreye girmeli.
        openPoll.close();
        PollEligibilityException ex = assertThrows(PollEligibilityException.class,
                () -> chain.verify(ctx(openPoll, OPTION_ID)));
        assertEquals(EligibilityFailure.POLL_CLOSED, ex.getFailure());
    }
}
