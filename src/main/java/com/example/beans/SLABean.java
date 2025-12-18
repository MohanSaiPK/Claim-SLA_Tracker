package com.example.beans;

import com.example.dao.SLADAO;
import com.example.model.SLA;
import com.example.model.SLAViolation;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@ManagedBean(name = "slaBean")
@ViewScoped
public class SLABean implements Serializable {

    private SLADAO slaDAO = new SLADAO();
    private List<SLAViolation> activeViolations = new java.util.ArrayList<>();

    private SLA sla = new SLA();
    private List<SLA> slaList = new java.util.ArrayList<>();
    private List<SLA> claimSLAStatus = new java.util.ArrayList<>();

    @PostConstruct
    public void init() {
        try {
            loadSLARules();
            loadSLAStatus();
            loadActiveViolations();
        } catch (Exception e) {
            e.printStackTrace(); // IMPORTANT
        }
    }

    public void loadActiveViolations() {
        System.out.println("=== SLABean: Loading active violations ===");
        List<SLAViolation> data = slaDAO.getActiveSlaViolations();
        activeViolations = (data != null) ? data : new ArrayList<>();
        System.out.println("=== SLABean: Loaded " + activeViolations.size() + " violations ===");
    }

    public List<SLAViolation> getActiveViolations() {
    return activeViolations;
}


    public void loadSLARules() {
        try {
            List<SLA> data = slaDAO.getSLARules();
            if (data != null) {
                slaList = data;
            }
        } catch (Exception e) {
            e.printStackTrace();
            slaList = new java.util.ArrayList<>();
        }
    }

    public void loadSLAStatus() {
        try {
            List<SLA> data = slaDAO.getClaimSLAStatus();
            if (data != null) {
                claimSLAStatus = data;
            }
        } catch (Exception e) {
            e.printStackTrace();
            claimSLAStatus = new java.util.ArrayList<>();
        }
    }

    public void addSLARule() {
        try {
            slaDAO.addSLARule(sla);
            sla = new SLA();
            loadSLARules();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public SLA getSla() {
        return sla;
    }

    public List<SLA> getSlaList() {
        return slaList;
    }

    public List<SLA> getClaimSLAStatus() {
        return claimSLAStatus;
    }

    // Calculate average overdue hours from active violations
    public int getAverageOverdueHours() {
        if (activeViolations == null || activeViolations.isEmpty()) {
            return 0;
        }

        int totalOverdueHours = 0;
        int count = 0;

        for (SLAViolation violation : activeViolations) {
            int overdue = violation.getHoursElapsed() - violation.getMaxHours();
            if (overdue > 0) {
                totalOverdueHours += overdue;
                count++;
            }
        }

        return count > 0 ? totalOverdueHours / count : 0;
    }

    // Get violations from this week (showing all active violations)
    public int getThisWeekViolations() {
        if (activeViolations == null || activeViolations.isEmpty()) {
            return 0;
        }
        // Since we don't have violation_time data, return all active violations
        return activeViolations.size();
    }
}
