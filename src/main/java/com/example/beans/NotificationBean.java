package com.example.beans;

import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.io.Serializable;
import com.example.dao.SLADAO;
import com.example.model.SLAViolation;

@ManagedBean(name = "notificationBean")
@ViewScoped

public class NotificationBean implements Serializable {
    private SLADAO violationDAO;
    private List<SLAViolation> violations;

    @PostConstruct
    public void init() {
        violationDAO = new SLADAO();
        loadViolations();
    }

    public void loadViolations() {
        // call DAO / service
        violations = violationDAO.getActiveSlaViolations();
    }

    public int getViolationCount() {
        return violations == null ? 0 : violations.size();
    }

    public List<SLAViolation> getViolations() {
        return violations;
    }
}
