package com.example.dao;

import com.example.model.Dashboard;
import com.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {

    /*
     * =========================================================
     * KPI SECTION
     * =========================================================
     */

    public Dashboard fetchDashboardStats() {

        Dashboard dashboard = new Dashboard();

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.err.println("DashboardDAO: DB connection is null");
                return dashboard;
            }

            /* ---------- TOTAL CLAIMS ---------- */
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM pkms_claims");
                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    dashboard.setTotalClaims(rs.getInt(1));
                }
            }

            /* ---------- OPEN CLAIMS ---------- */
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) " +
                            "FROM pkms_claims " +
                            "WHERE claim_status IN ('OPEN','NEW','REVIEW')");
                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    dashboard.setOpenClaims(rs.getInt(1));
                }
            }

            /* ---------- ACTIVE SLA VIOLATIONS ---------- */
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM pkms_view_claim_sla_status WHERE sla_status='VIOLATED'");
                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    dashboard.setTotalViolations(rs.getInt(1));
                }
            } catch (Exception e) {
                System.err.println("DashboardDAO: Failed totalViolations - " + e.getMessage());
            }

            /* ---------- ACTIVE AGENTS ---------- */
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM pkms_agents WHERE is_active=1");
                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    dashboard.setTotalAgents(rs.getInt(1));
                }
                } catch (Exception e) {
                System.err.println("DashboardDAO: Failed totalAgents - " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("DashboardDAO: Failed to fetch dashboard KPIs");
            e.printStackTrace();
        }

        return dashboard;
    }

    /*
     * =========================================================
     * CHART DATA SECTION
     * =========================================================
     */

    /* ---------- CLAIM STATUS DISTRIBUTION (PIE) ---------- */
    public Map<String, Integer> getClaimStatusCounts() {

        Map<String, Integer> data = new LinkedHashMap<>();

        String sql = "SELECT " +
                "  CASE " +
                "    WHEN claim_status IN ('OPEN','NEW','REVIEW') THEN 'OPEN' " +
                "    WHEN claim_status = 'CLOSED' THEN 'CLOSED' " +
                "    ELSE 'OTHER' " +
                "  END AS status, " +
                "  COUNT(*) AS count " +
                "FROM pkms_claims " +
                "GROUP BY " +
                "  CASE " +
                "    WHEN claim_status IN ('OPEN','NEW','REVIEW') THEN 'OPEN' " +
                "    WHEN claim_status = 'CLOSED' THEN 'CLOSED' " +
                "    ELSE 'OTHER' " +
                "  END";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.put(rs.getString("status"), rs.getInt("count"));
            }

        } catch (Exception e) {
            System.err.println("DashboardDAO: Failed claim status distribution");
            e.printStackTrace();
        }

        return data;
    }

    /* ---------- SLA VIOLATIONS TREND (LINE) ---------- */
    public Map<String, Integer> getDailyViolationTrend() {

        Map<String, Integer> data = new LinkedHashMap<>();

        String sql = "SELECT " +
                "  CONVERT(VARCHAR(10), violation_time, 120) AS date_key, " +
                "  COUNT(*) AS count " +
                "FROM pkms_sla_violations " +
                "WHERE violation_time >= DATEADD(DAY, -7, GETDATE()) " +
                "GROUP BY CONVERT(VARCHAR(10), violation_time, 120) " +
                "ORDER BY date_key";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.put(rs.getString("date_key"), rs.getInt("count"));
            }

            /* Ensure chart continuity if no data exists */
            if (data.isEmpty()) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                java.util.Calendar cal = java.util.Calendar.getInstance();

                for (int i = 6; i >= 0; i--) {
                    cal = java.util.Calendar.getInstance();
                    cal.add(java.util.Calendar.DATE, -i);
                    data.put(sdf.format(cal.getTime()), 0);
                }
            }

        } catch (Exception e) {
            System.err.println("DashboardDAO: Failed SLA trend");
            e.printStackTrace();
        }

        return data;
    }

    /* ---------- VIOLATIONS BY CLAIM TYPE (PIE) ---------- */
    public Map<String, Integer> getViolationsByClaimType() {

        Map<String, Integer> data = new LinkedHashMap<>();

        String sql = "SELECT c.claim_type, COUNT(*) AS count " +
                "FROM pkms_sla_violations v " +
                "JOIN pkms_claims c ON v.claim_id = c.claim_id " +
                "GROUP BY c.claim_type";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.put(rs.getString("claim_type"), rs.getInt("count"));
            }

            if (data.isEmpty()) {
                data.put("No Active Violations", 1);
            }

        } catch (Exception e) {
            System.err.println("DashboardDAO: Failed violations by claim type");
            e.printStackTrace();
            data.clear();
            data.put("Data Unavailable", 1);
        }

        return data;
    }
}
