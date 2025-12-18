package com.example.model;

import java.util.Date;

public class SLAViolation {

    private int claimId;
    private String claimType;
    private int maxHours;
    private int hoursElapsed;
    private String slaStatus;
    private Date violationTime;
    private String agentName;

    public int getClaimId() {
        return claimId;
    }
    public void setClaimId(int claimId) {
        this.claimId = claimId;
    }

    public String getClaimType() {
        return claimType;
    }
    public void setClaimType(String claimType) {
        this.claimType = claimType;
    }

    public int getMaxHours() {
        return maxHours;
    }
    public void setMaxHours(int maxHours) {
        this.maxHours = maxHours;
    }

    public int getHoursElapsed() {
        return hoursElapsed;
    }
    public void setHoursElapsed(int hoursElapsed) {
        this.hoursElapsed = hoursElapsed;
    }

    public String getSlaStatus() {
        return slaStatus;
    }
    public void setSlaStatus(String slaStatus) {
        this.slaStatus = slaStatus;
    }

    public Date getViolationTime() {
        return violationTime;
    }
    public void setViolationTime(Date violationTime) {
        this.violationTime = violationTime;
    }

    public String getAgentName() {
        return agentName;
    }
    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    // Computed property for breached hours
    public int getBreachedHours() {
        return hoursElapsed > maxHours ? (hoursElapsed - maxHours) : 0;
    }
}
