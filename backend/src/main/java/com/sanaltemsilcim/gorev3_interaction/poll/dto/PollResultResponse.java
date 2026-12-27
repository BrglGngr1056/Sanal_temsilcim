package com.sanaltemsilcim.gorev3_interaction.poll.dto;

import java.util.List;

public class PollResultResponse {
    private Long pollId;
    private String question;
    private long totalVotes;
    private List<OptionResult> results;

    public PollResultResponse() {}

    public PollResultResponse(
            Long pollId, String question, long totalVotes, List<OptionResult> results) {
        this.pollId = pollId;
        this.question = question;
        this.totalVotes = totalVotes;
        this.results = results;
    }

    public Long getPollId() {
        return pollId;
    }

    public void setPollId(Long pollId) {
        this.pollId = pollId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(long totalVotes) {
        this.totalVotes = totalVotes;
    }

    public List<OptionResult> getResults() {
        return results;
    }

    public void setResults(List<OptionResult> results) {
        this.results = results;
    }

    public static class OptionResult {
        private Long optionId;
        private String text;
        private long voteCount;
        private double percentage;

        public OptionResult() {}

        public OptionResult(Long optionId, String text, long voteCount, double percentage) {
            this.optionId = optionId;
            this.text = text;
            this.voteCount = voteCount;
            this.percentage = percentage;
        }

        public Long getOptionId() {
            return optionId;
        }

        public void setOptionId(Long optionId) {
            this.optionId = optionId;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public long getVoteCount() {
            return voteCount;
        }

        public void setVoteCount(long voteCount) {
            this.voteCount = voteCount;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }
    }
}
