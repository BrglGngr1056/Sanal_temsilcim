package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

/**
 * Chain of Responsibility: ortak iskelet (Template Method ile birlikte).
 * "Sonraki halkaya devret" davranışı burada tek yerde yazılır; somut halkalar yalnızca
 * kendi şartını {@link #check(VoteContext)} içinde yazar.
 */
public abstract class AbstractPollEligibilityHandler implements PollEligibilityHandler {

    private PollEligibilityHandler next;

    @Override
    public PollEligibilityHandler linkWith(PollEligibilityHandler next) {
        this.next = next;
        return next;
    }

    /** final: devretme mantığı alt sınıflarda yanlışlıkla bozulamasın. */
    @Override
    // TASARIM KALIBI | Template Method / Chain of Responsibility | Her halka kendi check metodunu çalıştırır. Kontrol geçerse sıradaki halkaya devreder.
    public final void handle(VoteContext context) {
        check(context);
        if (next != null) {
            next.handle(context);
        }
    }

    /** Bu halkanın kendi şartı. Şart sağlanmıyorsa {@link #reject} ile istisna fırlatılır. */
    protected abstract void check(VoteContext context);

    protected PollEligibilityException reject(EligibilityFailure failure, String message) {
        return new PollEligibilityException(failure, message);
    }
}
