package com.example.dao;

import com.example.model.SLA;
import com.example.model.SLAViolation;
import com.example.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SLADAO {

    public void addSLARule(SLA sla) {
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL pkms_add_sla_rule(?, ?)}")) {

            cs.setString(1, sla.getClaimType());
            cs.setInt(2, sla.getMaxHours());

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public List<SLAViolation> getActiveSlaViolations() {
    List<SLAViolation> list = new ArrayList<>();

    String sql =
        "SELECT s.claim_id, s.claim_type, s.max_hours, s.hours_elapsed, s.sla_status, a.agent_name " +
        "FROM pkms_view_claim_sla_status s " +
        "LEFT JOIN pkms_claims c ON s.claim_id = c.claim_id " +
        "LEFT JOIN pkms_agents a ON c.assigned_agent_id = a.agent_id " +
        "WHERE s.sla_status = 'VIOLATED' AND (c.claim_status IS NULL OR c.claim_status <> 'CLOSED') " +
        "ORDER BY s.hours_elapsed DESC";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        System.out.println("=== Executing SLA Violations Query ===");
        while (rs.next()) {
            SLAViolation v = new SLAViolation();
            v.setClaimId(rs.getInt("claim_id"));
            v.setClaimType(rs.getString("claim_type"));
            v.setMaxHours(rs.getInt("max_hours"));
            v.setHoursElapsed(rs.getInt("hours_elapsed"));
            v.setSlaStatus(rs.getString("sla_status"));
            v.setAgentName(rs.getString("agent_name"));
            list.add(v);
            System.out.println("Found violation: Claim ID " + v.getClaimId() + ", Type: " + v.getClaimType() + ", Agent: " + v.getAgentName());
        }
        System.out.println("Total violations found: " + list.size());

    } catch (Exception e) {
        System.err.println("ERROR in getActiveSlaViolations: " + e.getMessage());
        e.printStackTrace();
    }

    return list;
}



    public List<SLA> getSLARules() {
        List<SLA> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM pkms_sla_rules")) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                SLA s = new SLA();
                s.setSlaRuleId(rs.getInt("sla_rule_id"));
                s.setClaimType(rs.getString("claim_type"));
                s.setMaxHours(rs.getInt("max_hours"));

                list.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    //SLA Status-GET
    public List<SLA> getClaimSLAStatus() {
    List<SLA> list = new ArrayList<>();

    String sql = "SELECT * FROM pkms_view_claim_sla_status s " +
        "LEFT JOIN pkms_claims c ON s.claim_id = c.claim_id " +
        "WHERE s.sla_status ='VIOLATED' AND (c.claim_status IS NULL OR c.claim_status <> 'CLOSED') " +
        "ORDER BY s.claim_id DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            SLA s = new SLA();
            
            s.setClaimId(rs.getInt("claim_id"));
            s.setClaimType(rs.getString("claim_type"));
            s.setMaxHours(rs.getInt("max_hours"));
            s.setHoursElapsed(rs.getInt("hours_elapsed"));
            s.setSlaStatus(rs.getString("sla_status"));

            list.add(s);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}

}
