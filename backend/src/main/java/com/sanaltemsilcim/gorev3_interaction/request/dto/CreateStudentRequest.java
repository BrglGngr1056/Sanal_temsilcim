package com.sanaltemsilcim.gorev3_interaction.request.dto;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateStudentRequest {
    @NotNull(message = "acilanDersId zorunludur")
    private Long acilanDersId;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long studentId;

    @NotNull(message = "Talep tipi zorunludur (REQUEST veya COMPLAINT)")
    private RequestType type;

    @NotBlank(message = "Konu boş olamaz")
    @Size(max = 200, message = "Konu en fazla 200 karakter olabilir")
    private String subject;

    @NotBlank(message = "Açıklama boş olamaz")
    @Size(max = 2000, message = "Açıklama en fazla 2000 karakter olabilir")
    private String description;

    public CreateStudentRequest() {}

    public CreateStudentRequest(
            Long acilanDersId,
            Long studentId,
            RequestType type,
            String subject,
            String description) {
        this.acilanDersId = acilanDersId;
        this.studentId = studentId;
        this.type = type;
        this.subject = subject;
        this.description = description;
    }

    public Long getAcilanDersId() {
        return acilanDersId;
    }

    public void setAcilanDersId(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public RequestType getType() {
        return type;
    }

    public void setType(RequestType type) {
        this.type = type;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
