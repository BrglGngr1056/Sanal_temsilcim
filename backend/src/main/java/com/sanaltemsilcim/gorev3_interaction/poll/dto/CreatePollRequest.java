package com.sanaltemsilcim.gorev3_interaction.poll.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public class CreatePollRequest {
    @NotNull(message = "acilanDersId zorunludur")
    private Long acilanDersId;

    @NotBlank(message = "Anket sorusu boş olamaz")
    @Size(max = 255, message = "Anket sorusu en fazla 255 karakter olabilir")
    private String question;

    @Size(max = 2000, message = "Açıklama en fazla 2000 karakter olabilir")
    private String description;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long createdBy;

    @NotNull(message = "Bitiş zamanı zorunludur")
    @Future(message = "Bitiş zamanı gelecekte olmalıdır")
    private Instant expiresAt;

    @NotNull(message = "Seçenekler zorunludur")
    @Size(min = 2, max = 10, message = "Anket 2 ile 10 arasında seçenek içermelidir")
    private List<
                    @NotBlank(message = "Seçenek metni boş olamaz")
                    @Size(max = 200, message = "Seçenek en fazla 200 karakter olabilir") String>
            options;

    public CreatePollRequest() {}

    public CreatePollRequest(
            Long acilanDersId,
            String question,
            String description,
            Long createdBy,
            Instant expiresAt,
            List<String> options) {
        this.acilanDersId = acilanDersId;
        this.question = question;
        this.description = description;
        this.createdBy = createdBy;
        this.expiresAt = expiresAt;
        this.options = options;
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

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }
}
