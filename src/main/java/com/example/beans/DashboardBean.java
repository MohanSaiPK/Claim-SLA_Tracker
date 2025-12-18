package com.example.beans;

import com.example.dao.DashboardDAO;
import com.example.model.Dashboard;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.primefaces.model.chart.Axis;
import org.primefaces.model.chart.AxisType;
import org.primefaces.model.chart.LineChartModel;
import org.primefaces.model.chart.LineChartSeries;
import org.primefaces.model.chart.PieChartModel;

import java.io.Serializable;
import java.util.Map;
@ManagedBean(name = "dashboardBean")
@ViewScoped
public class DashboardBean implements Serializable {
    private Dashboard dashboard;

    private DashboardDAO dashboardDAO = new DashboardDAO();

    // Charts
    private PieChartModel claimStatusPie;
    private LineChartModel slaTrendLine;
    private PieChartModel violationsByRulePie;

    @PostConstruct
    public void init() {
        dashboard = dashboardDAO.fetchDashboardStats();
        buildCharts();
    }

    private void buildCharts() {
        buildClaimStatusPie();
        buildSlaTrendLine();
        buildViolationsByRulePie();
    }

    private void buildClaimStatusPie() {
        claimStatusPie = new PieChartModel();
        Map<String, Integer> data = dashboardDAO.getClaimStatusCounts();
        data.forEach(claimStatusPie::set);
        
        claimStatusPie.setTitle("Claims by Status");
        claimStatusPie.setLegendPosition("e");
        claimStatusPie.setShowDataLabels(true);
        claimStatusPie.setSeriesColors("2563eb,10b981,f59e0b,ef4444");
    }

    private void buildSlaTrendLine() {

    slaTrendLine = new LineChartModel();
    LineChartSeries series = new LineChartSeries();
    series.setLabel("Violations");

    Map<String, Integer> trendData = dashboardDAO.getDailyViolationTrend();

    int index = 1;
    for (Map.Entry<String, Integer> entry : trendData.entrySet()) {
        series.set(index, entry.getValue());
        index++;
    }

    slaTrendLine.addSeries(series);

    slaTrendLine.setTitle("SLA Violations - Last 7 Days");
    slaTrendLine.setLegendPosition("ne");
    slaTrendLine.setAnimate(true);
    slaTrendLine.setSeriesColors("ef4444");

    // ✅ IMPORTANT AXIS CONFIG
    Axis xAxis = slaTrendLine.getAxis(AxisType.X);
    xAxis.setLabel("Last 7 Days");

    Axis yAxis = slaTrendLine.getAxis(AxisType.Y);
    yAxis.setLabel("Violations");
    yAxis.setMin(0);
}


    private void buildViolationsByRulePie() {
        violationsByRulePie = new PieChartModel();
        Map<String, Integer> data = dashboardDAO.getViolationsByClaimType();
        data.forEach(violationsByRulePie::set);
        
        violationsByRulePie.setTitle("Violations by Type");
        violationsByRulePie.setLegendPosition("e");
        violationsByRulePie.setShowDataLabels(true);
        violationsByRulePie.setSeriesColors("dc2626,f59e0b,3b82f6,8b5cf6");
    }

    /* ========= GETTERS ========= */

    public Dashboard getDashboard() {
        return dashboard != null ? dashboard : new Dashboard();
    }

    public int getTotalClaims() {
        return dashboard != null ? dashboard.getTotalClaims() : 0;
    }

    public int getOpenClaims() {
        return dashboard != null ? dashboard.getOpenClaims() : 0;
    }

    public int getTotalViolations() {
        return dashboard != null ? dashboard.getTotalViolations() : 0;
    }

    public int getTotalAgents() {
        return dashboard != null ? dashboard.getTotalAgents() : 0;
    }

    public PieChartModel getClaimStatusPie() {
        return claimStatusPie;
    }

    public LineChartModel getSlaTrendLine() {
        return slaTrendLine;
    }

    public PieChartModel getViolationsByRulePie() {
        return violationsByRulePie;
    }
    
}
