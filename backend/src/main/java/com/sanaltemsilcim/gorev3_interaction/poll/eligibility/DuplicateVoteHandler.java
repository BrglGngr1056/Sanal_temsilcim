package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollVoteRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

/**
 * 4. halka: kullanıcı bu ankette daha önce oy kullanmamış olmalı. (Eşzamanlı iki istek için son
 * savunma hattı veritabanındaki uk_anket_oy_anket_kullanici kısıtıdır.)
 */
@Component
@RequiredArgsConstructor
public class DuplicateVoteHandler extends AbstractPollEligibilityHandler {

    private final PollVoteRepository pollVoteRepository;

    @Override
    // TASARIM KALIBI | Chain of Responsibility | Bu halka kullanıcının aynı ankette daha önce oy
    // kullanıp kullanmadığını denetler.
    protected void check(VoteContext context) {
        if (pollVoteRepository.existsByPollIdAndVoterId(
                context.getPoll().getId(), context.getVoterId())) {
            throw reject(EligibilityFailure.ALREADY_VOTED, "Bu ankette zaten oy kullandınız.");
        }
    }
}
