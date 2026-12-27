package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import com.sanaltemsilcim.gorev3_interaction.poll.repository.PollOptionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

/**
 * 3. halka: seçilen seçenek bu ankete ait olmalı. optionId verilmemişse (yalnızca katılım uygunluğu
 * sorgulanıyorsa) bu halka atlanır.
 */
@Component
@RequiredArgsConstructor
public class OptionBelongsToPollHandler extends AbstractPollEligibilityHandler {

    private final PollOptionRepository pollOptionRepository;

    @Override
    // TASARIM KALIBI | Chain of Responsibility | Bu halka seçeneğin ilgili ankete ait olduğunu
    // denetler.
    protected void check(VoteContext context) {
        if (context.getOptionId() == null) {
            return;
        }
        boolean belongs =
                pollOptionRepository.existsByIdAndPollId(
                        context.getOptionId(), context.getPoll().getId());
        if (!belongs) {
            throw reject(EligibilityFailure.INVALID_OPTION, "Seçilen seçenek bu ankete ait değil.");
        }
    }
}
