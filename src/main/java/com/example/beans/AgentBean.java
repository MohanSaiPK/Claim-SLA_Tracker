package com.example.beans;

import com.example.dao.AgentDAO;
import com.example.model.Agent;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.event.RowEditEvent;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@ManagedBean(name = "agentBean")
@ViewScoped
public class AgentBean implements Serializable {

    private AgentDAO agentDAO = new AgentDAO();

    private Agent agent = new Agent();
    private List<Agent> agentList;
    private List<Agent> filteredAgentList;
    private Agent selectedAgent;
    private String filterId;

    @PostConstruct
    public void init() {
        loadAgents();
        // Read agentId from URL parameter and set as filter
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap();
        String agentIdParam = params.get("agentId");
        if (agentIdParam != null && !agentIdParam.isEmpty()) {
            filterId = agentIdParam;
        }
    }

    public void loadAgents() {
        agentList = agentDAO.getAgentPerformance();
    }

    public void addAgent() {
        agentDAO.addAgent(agent);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Agent added successfully"));
        agent = new Agent();
        loadAgents();
    }

    public void onRowEdit(RowEditEvent event) {
        Agent editedAgent = (Agent) event.getObject();
        agentDAO.updateAgent(editedAgent);
        loadAgents();
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Agent Updated", 
                "Agent ID " + editedAgent.getAgentId() + " updated"));
    }

    public void prepareDelete(Agent agent) {
    this.selectedAgent = agent;
}

public void confirmDelete() {
    if (selectedAgent != null) {
        agentDAO.deleteAgent(selectedAgent.getAgentId());
        loadAgents();

        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Agent Deleted",
                    "Agent ID: " + selectedAgent.getAgentId()));

        selectedAgent = null;
    }
}

    public void deleteAgent(Agent agent) {
        agentDAO.deleteAgent(agent.getAgentId());
        loadAgents();
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage("Agent Deleted", "Agent ID: " + agent.getAgentId()));
    }

    // GETTERS & SETTERS
    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public List<Agent> getAgentList() {
        return agentList;
    }

    public void setAgentList(List<Agent> agentList) {
        this.agentList = agentList;
    }

    public String getFilterId() {
        return filterId;
    }

    public void setFilterId(String filterId) {
        this.filterId = filterId;
    }

    public List<Agent> getFilteredAgentList() {
        return filteredAgentList;
    }

    public void setFilteredAgentList(List<Agent> filteredAgentList) {
        this.filteredAgentList = filteredAgentList;
    }

    public void clearFilter() {
        this.filterId = null;
    }
}
