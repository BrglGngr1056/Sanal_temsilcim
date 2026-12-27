package com.sanaltemsilcim.gorev3_interaction.team.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CreateTeamRequest {
    @NotNull(message = "acilanDersId zorunludur")
    private Long acilanDersId;

    @NotBlank(message = "Takım adı boş olamaz")
    @Size(max = 150, message = "Takım adı en fazla 150 karakter olabilir")
    private String name;

    @io.swagger.v3.oas.annotations.media.Schema(
            accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY)
    private Long leaderId;

    @Min(value = 2, message = "Takım kontenjanı en az 2 olmalıdır")
    @Max(value = 8, message = "Takım kontenjanı en fazla 8 olabilir")
    private Integer quota;

    @Size(max = 7, message = "En fazla 7 ek üye verilebilir")
    private List<@NotNull(message = "Üye kimliği boş olamaz") Long> memberIds;

    public CreateTeamRequest() {}

    public CreateTeamRequest(
            Long acilanDersId, String name, Long leaderId, Integer quota, List<Long> memberIds) {
        this.acilanDersId = acilanDersId;
        this.name = name;
        this.leaderId = leaderId;
        this.quota = quota;
        this.memberIds = memberIds;
    }

    public Long getAcilanDersId() {
        return acilanDersId;
    }

    public void setAcilanDersId(Long acilanDersId) {
        this.acilanDersId = acilanDersId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    public Integer getQuota() {
        return quota;
    }

    public void setQuota(Integer quota) {
        this.quota = quota;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
