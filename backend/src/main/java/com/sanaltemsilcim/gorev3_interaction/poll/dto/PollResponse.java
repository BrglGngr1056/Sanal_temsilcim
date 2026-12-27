package com.sanaltemsilcim.gorev3_interaction.poll.dto;

import com.sanaltemsilcim.gorev3_interaction.poll.entity.Poll;
import com.sanaltemsilcim.gorev3_interaction.poll.entity.PollOption;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PollResponse {
    private Long id;
    private Long acilanDersId;
    private String question;
    private String description;
    private Long createdBy;
    private Instant createdAt;
    private Instant expiresAt;
    private boolean active;
    private List<OptionResponse> options;

    public PollResponse() {}

    public PollResponse(
            Long id,
            Long acilanDersId,
            String question,
            String description,
            Long createdBy,
            Instant createdAt,
            Instant expiresAt,
            boolean active,
            List<OptionResponse> options) {
        this.id = id;
        this.acilanDersId = acilanDersId;
        this.question = question;
        this.description = description;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.active = active;
        this.options = options;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAcilanDersId() {
        return acilanDersId;
    }

    public void setAcilanDersId(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<OptionResponse> getOptions() {
        return options;
    }

    public void setOptions(List<OptionResponse> options) {
        this.options = options;
    }

    public static class OptionResponse {
        private Long id;
        private String text;

        public OptionResponse() {}

        public OptionResponse(Long id, String text) {
            this.id = id;
            this.text = text;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        static OptionResponse from(PollOption option) {
            return new OptionResponse(option.getId(), option.getText());
        }
    }

    public static PollResponse from(Poll poll) {
        List<OptionResponse> options = new ArrayList<>();
        for (PollOption item : poll.getOptions()) {
            options.add(OptionResponse.from(item));
        }
        return new PollResponse(
                poll.getId(),
                poll.getAcilanDersId(),
                poll.getQuestion(),
                poll.getDescription(),
                poll.getCreatedBy(),
                poll.getCreatedAt(),
                poll.getExpiresAt(),
                poll.isOpenForVoting(Instant.now()),
                options);
    }
}
