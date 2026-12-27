package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import com.sanaltemsilcim.gorev3_interaction.common.academic.AcademicLookup;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

/**
 * 2. halka: oy veren, anketin yapıldığı derse AKTİF kayıtlı bir öğrenci olmalı.
 * (ogrenci_ders_kayit.durum = 'AKTIF'; BIRAKTI veya TAMAMLANDI olanlar ankete alınmaz.)
 */
@Component
@RequiredArgsConstructor
public class ActiveStudentHandler extends AbstractPollEligibilityHandler {

    private final AcademicLookup academicLookup;

    @Override
    // TASARIM KALIBI | Chain of Responsibility | Bu halka öğrencinin ilgili derste aktif kaydını
    // denetler.
    protected void check(VoteContext context) {
        boolean eligible =
                academicLookup.isActiveStudentOfCourse(
                        context.getVoterId(), context.getPoll().getAcilanDersId());
        if (!eligible) {
            throw reject(
                    EligibilityFailure.NOT_ACTIVE_STUDENT,
                    "Ankete katılmak için bu derse aktif kayıtlı bir öğrenci olmalısınız.");
        }
    }
}
