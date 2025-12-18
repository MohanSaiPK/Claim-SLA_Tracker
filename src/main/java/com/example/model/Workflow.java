package com.example.model;

import java.util.Date;

public class Workflow {

    private int workflowId;
    private int claimId;
    private int stepId;
    private String stepName;
    private String stepStatus;
    private int assignedAgentId;
    private Date startedAt;
    private Date completedAt;

    public int getWorkflowId() { return workflowId; }
    public void setWorkflowId(int workflowId) { this.workflowId = workflowId; }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getStepId() { return stepId; }
    public void setStepId(int stepId) { this.stepId = stepId; }

    public String getStepName() { return stepName; }
    public void setStepName(String stepName) { this.stepName = stepName; }

    public String getStepStatus() { return stepStatus; }
    public void setStepStatus(String stepStatus) { this.stepStatus = stepStatus; }

    public int getAssignedAgentId() { return assignedAgentId; }
    public void setAssignedAgentId(int assignedAgentId) { this.assignedAgentId = assignedAgentId; }

    public Date getStartedAt() { return startedAt; }
    public void setStartedAt(Date startedAt) { this.startedAt = startedAt; }

    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }
}
