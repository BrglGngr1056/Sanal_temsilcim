package com.sanaltemsilcim.gorev3_interaction.team.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddTeamMemberRequest {
    @NotNull(message = "studentId zorunludur")
    private Long studentId;

    @Size(max = 50, message = "Rol en fazla 50 karakter olabilir")
    private String role;

    public AddTeamMemberRequest() {}

    public AddTeamMemberRequest(Long studentId, String role) {
        this.studentId = studentId;
        this.role = role;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
