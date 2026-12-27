package com.sanaltemsilcim.gorev3_interaction.team.dto;

import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;
import com.sanaltemsilcim.gorev3_interaction.team.entity.TeamMember;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TeamResponse {
    private Long id;
    private Long acilanDersId;
    private String name;
    private Long leaderId;
    private int quota;
    private int memberCount;
    private int remainingSlots;
    private boolean full;
    private Instant createdAt;
    private List<MemberResponse> members;

    public TeamResponse() {}

    public TeamResponse(
            Long id,
            Long acilanDersId,
            String name,
            Long leaderId,
            int quota,
            int memberCount,
            int remainingSlots,
            boolean full,
            Instant createdAt,
            List<MemberResponse> members) {
        this.id = id;
        this.acilanDersId = acilanDersId;
        this.name = name;
        this.leaderId = leaderId;
        this.quota = quota;
        this.memberCount = memberCount;
        this.remainingSlots = remainingSlots;
        this.full = full;
        this.createdAt = createdAt;
        this.members = members;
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

    public int getQuota() {
        return quota;
    }

    public void setQuota(int quota) {
        this.quota = quota;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public int getRemainingSlots() {
        return remainingSlots;
    }

    public void setRemainingSlots(int remainingSlots) {
        this.remainingSlots = remainingSlots;
    }

    public boolean isFull() {
        return full;
    }

    public void setFull(boolean full) {
        this.full = full;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<MemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<MemberResponse> members) {
        this.members = members;
    }

    public static class MemberResponse {
        private Long id;
        private Long studentId;
        private String role;
        private Instant joinedAt;

        public MemberResponse() {}

        public MemberResponse(Long id, Long studentId, String role, Instant joinedAt) {
            this.id = id;
            this.studentId = studentId;
            this.role = role;
            this.joinedAt = joinedAt;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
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

        public Instant getJoinedAt() {
            return joinedAt;
        }

        public void setJoinedAt(Instant joinedAt) {
            this.joinedAt = joinedAt;
        }

        static MemberResponse from(TeamMember m) {
            return new MemberResponse(m.getId(), m.getStudentId(), m.getRole(), m.getJoinedAt());
        }
    }

    public static TeamResponse from(ProjectTeam t) {
        List<MemberResponse> members = new ArrayList<>();
        for (TeamMember item : t.getMembers()) {
            members.add(MemberResponse.from(item));
        }
        return new TeamResponse(
                t.getId(),
                t.getAcilanDersId(),
                t.getName(),
                t.getLeaderId(),
                t.getQuota(),
                t.memberCount(),
                t.remainingSlots(),
                t.isFull(),
                t.getCreatedAt(),
                members);
    }
}
