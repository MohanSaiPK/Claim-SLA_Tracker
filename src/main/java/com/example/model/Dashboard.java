package com.example.model;


public class Dashboard {
    private int totalClaims;
    private int openClaims;
    private int totalViolations;
    private int totalAgents;

    public int getTotalClaims() { return totalClaims; }
    public void setTotalClaims(int totalClaims) { this.totalClaims = totalClaims; }

    public int getOpenClaims() { return openClaims; }
    public void setOpenClaims(int openClaims) { this.openClaims = openClaims; }

    public int getTotalViolations() { return totalViolations; }
    public void setTotalViolations(int totalViolations) { this.totalViolations = totalViolations; }

    public int getTotalAgents() { return totalAgents; }
    public void setTotalAgents(int totalAgents) { this.totalAgents = totalAgents; }
}
