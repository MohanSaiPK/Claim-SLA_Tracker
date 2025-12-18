package com.example.model;

public class Agent {

    private int agentId;
    private String agentName;
    private String email;
    private String phone;
    private int totalClaims;
    private int openClaims;
    private int violationsHandled;

    public int getTotalClaims() {
        return totalClaims;
    }

    public void setTotalClaims(int totalClaims) {
        this.totalClaims = totalClaims;
    }

    public int getOpenClaims() {
        return openClaims;
    }

    public void setOpenClaims(int openClaims) {
        this.openClaims = openClaims;
    }

    public int getViolationsHandled() {
        return violationsHandled;
    }

    public void setViolationsHandled(int violationsHandled) {
        this.violationsHandled = violationsHandled;
    }

    public int getAgentId() {
        return agentId;
    }

    public void setAgentId(int agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
