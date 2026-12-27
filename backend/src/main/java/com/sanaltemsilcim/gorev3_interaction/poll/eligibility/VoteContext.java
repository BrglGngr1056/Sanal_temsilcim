package com.sanaltemsilcim.gorev3_interaction.poll.eligibility;

import com.sanaltemsilcim.gorev3_interaction.poll.entity.Poll;

import java.time.Instant;

/**
 * Zincirdeki her halkanın üzerinde çalıştığı değiştirilemez istek bilgisi.
 *
 * @param poll oy verilmek istenen anket
 * @param optionId seçilen seçenek (yalnızca "katılabilir miyim?" sorgusunda null olabilir)
 * @param voterId oy veren kullanıcı
 * @param now kontrolün yapıldığı an (testte sabitlenebilsin diye dışarıdan verilir)
 */
public class VoteContext {
    private Poll poll;
    private Long optionId;
    private Long voterId;
    private Instant now;

    public VoteContext() {}

    public VoteContext(Poll poll, Long optionId, Long voterId, Instant now) {
        this.poll = poll;
        this.optionId = optionId;
        this.voterId = voterId;
        this.now = now;
    }

    public Poll getPoll() {
        return poll;
    }

    public void setPoll(Poll poll) {
        this.poll = poll;
    }

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public Long getVoterId() {
        return voterId;
    }

    public void setVoterId(Long voterId) {
        this.voterId = voterId;
    }

    public Instant getNow() {
        return now;
    }

    public void setNow(Instant now) {
        this.now = now;
    }
}
