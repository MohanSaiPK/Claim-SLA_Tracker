package com.example.beans;

import com.example.dao.WorkflowDAO;
import com.example.model.Workflow;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.io.Serializable;
import java.util.List;

@ManagedBean(name = "workflowBean")
@ViewScoped
public class WorkflowBean implements Serializable {

    private WorkflowDAO workflowDAO = new WorkflowDAO();

    private int claimId;
    private List<Workflow> workflowList;

    @PostConstruct
    public void init() {
        // Optional: preload something
    }

    public void loadWorkflow(int claimId) {
        this.claimId = claimId;
        workflowList = workflowDAO.getWorkflowProgress(claimId);
    }

    public void completeStep(int workflowId) {
        workflowDAO.completeStep(workflowId);
        loadWorkflow(claimId);
    }

    // GETTERS & SETTERS
    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public List<Workflow> getWorkflowList() { return workflowList; }
    public void setWorkflowList(List<Workflow> workflowList) { this.workflowList = workflowList; }
}
