package com.example.model;

public class SLA {

    private int slaRuleId;
    private String claimType;
    private int maxHours;
    private int claimId;
    private int hoursElapsed;
    private String slaStatus;

    public String getIcon(String cType) {
        switch (cType) {
            case "HEALTH":
                return "heart";
            case "VEHICLE":
                return "car";
            case "PROPERTY":
                return "home";
            case "TRAVEL":
                return "globe";
            default:
                return "tag";
        }

    }

    public int getClaimId() {
        return claimId;
    }

    public void setClaimId(int claimId) {
        this.claimId = claimId;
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

    public int getSlaRuleId() {
        return slaRuleId;
    }

    public void setSlaRuleId(int slaRuleId) {
        this.slaRuleId = slaRuleId;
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
}
