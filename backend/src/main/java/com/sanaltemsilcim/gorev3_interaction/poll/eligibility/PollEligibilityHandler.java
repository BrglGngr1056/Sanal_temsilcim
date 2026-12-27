package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

/**
 * Chain of Responsibility: "Handler" arayüzü.
 * Her halka kendi şartını denetler; şart sağlanıyorsa isteği zincirdeki sonraki halkaya iletir,
 * sağlanmıyorsa {@link PollEligibilityException} fırlatarak zinciri keser.
 */
public interface PollEligibilityHandler {

    /**
     * Sonraki halkayı bağlar ve bağlanan halkayı döndürür (zincir akıcı biçimde kurulabilsin diye):
     * {@code a.linkWith(b).linkWith(c).linkWith(d);}
     */
    PollEligibilityHandler linkWith(PollEligibilityHandler next);

    /** Şartı denetler ve (varsa) sonraki halkaya devreder. Şart bozuksa istisna fırlatır. */
    void handle(VoteContext context);
}
