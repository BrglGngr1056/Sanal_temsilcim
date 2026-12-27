package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import com.sanaltemsilcim.gorev3_interaction.poll.dto.EligibilityResponse;
import org.springframework.stereotype.Component;

/**
 * Chain of Responsibility: zinciri kuran ve dışarıya tek giriş noktası sunan sınıf (Client).
 * Sıra: PollOpen -> ActiveStudent -> OptionBelongsToPoll -> DuplicateVote.
 * Ucuz ve DB'siz kontroller başa, DB sorgusu gerektirenler sona konur.
 * Zincir yalnızca kurucuda bir kez bağlanır; sonrasında değişmez (iş parçacığı güvenlidir).
 */
@Component
public class PollEligibilityChain {

    private final PollEligibilityHandler first;

    public PollEligibilityChain(PollOpenHandler pollOpen,
                                ActiveStudentHandler activeStudent,
                                OptionBelongsToPollHandler optionBelongs,
                                DuplicateVoteHandler duplicateVote) {
        // TASARIM KALIBI | Chain of Responsibility | Anket açıklığı, aktif ders kaydı, seçenek ve tekrar oy kontrollerini sıraya bağlar.
        pollOpen.linkWith(activeStudent)
                .linkWith(optionBelongs)
                .linkWith(duplicateVote);
        this.first = pollOpen;
    }

    /** Şartlar sağlanmıyorsa PollEligibilityException fırlatır. */
    public void verify(VoteContext context) {
        first.handle(context);
    }

    /** Oy kullanmadan "bu kullanıcı ankete alınır mı?" sorusuna istisnasız cevap verir. */
    public EligibilityResponse evaluate(VoteContext context) {
        try {
            verify(context);
            return EligibilityResponse.createEligible();
        } catch (PollEligibilityException ex) {
            return EligibilityResponse.rejected(ex.getFailure(), ex.getMessage());
        }
    }
}
