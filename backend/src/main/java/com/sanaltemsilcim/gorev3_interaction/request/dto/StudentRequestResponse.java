package com.sanaltemsilcim.gorev3_interaction.request.dto;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestType;
import com.sanaltemsilcim.gorev3_interaction.request.entity.StudentRequest;

import org.springframework.beans.BeanUtils;

import java.time.Instant;

public class StudentRequestResponse {
    private Long id;
    private Long acilanDersId;
    private Long studentId;
    private RequestType type;
    private String subject;
    private String description;
    private RequestStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    public StudentRequestResponse() {}

    public StudentRequestResponse(
            Long id,
            Long acilanDersId,
            Long studentId,
            RequestType type,
            String subject,
            String description,
            RequestStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.acilanDersId = acilanDersId;
        this.studentId = studentId;
        this.type = type;
        this.subject = subject;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static StudentRequestResponse from(StudentRequest r) {
        StudentRequestResponse response = new StudentRequestResponse();
        BeanUtils.copyProperties(r, response);
        return response;
    }
}
