package com.sanaltemsilcim.gorev3_interaction.team.dto;

import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;

/** "Bu takıma yeni üye alınabilir mi?" sorgusunun cevabı. */
public class TeamQuotaResponse {
    private Long teamId;
    private int quota;
    private int memberCount;
    private int remainingSlots;
    private boolean full;

    public TeamQuotaResponse() {}

    public TeamQuotaResponse(
            Long teamId, int quota, int memberCount, int remainingSlots, boolean full) {
        this.teamId = teamId;
        this.quota = quota;
        this.memberCount = memberCount;
        this.remainingSlots = remainingSlots;
        this.full = full;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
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

    public static TeamQuotaResponse from(ProjectTeam t) {
        return new TeamQuotaResponse(
                t.getId(), t.getQuota(), t.memberCount(), t.remainingSlots(), t.isFull());
    }
}
