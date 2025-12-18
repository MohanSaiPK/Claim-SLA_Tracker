package com.example.dao;

import com.example.model.*;
import com.example.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {

    /* ================= DASHBOARD ================= */

    public List<Claim> getClaimDashboard() {
        List<Claim> list = new ArrayList<>();

        String sql =
            "SELECT c.claim_id, c.customer_name, c.claim_type, c.claim_status, " +
            "a.agent_id AS assigned_agent_id, a.agent_name, COUNT(v.violation_id) AS violation_count " +
            "FROM pkms_claims c " +
            "LEFT JOIN pkms_agents a ON c.assigned_agent_id = a.agent_id " +
            "LEFT JOIN pkms_sla_violations v ON c.claim_id = v.claim_id " +
            "GROUP BY c.claim_id, c.customer_name, c.claim_type, c.claim_status, a.agent_id, a.agent_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Claim c = new Claim();
                c.setClaimId(rs.getInt("claim_id"));
                c.setCustomerName(rs.getString("customer_name"));
                c.setClaimType(rs.getString("claim_type"));
                c.setClaimStatus(rs.getString("claim_status"));
                // populate both agent id and name (agent_id may be null in DB)
                try {
                    int aid = rs.getInt("assigned_agent_id");
                    if (rs.wasNull()) {
                        c.setAssignedAgentId(null);
                    } else {
                        c.setAssignedAgentId(aid);
                    }
                } catch (SQLException ex) {
                    // fallback: if the column isn't present or cannot be read, leave as null
                    c.setAssignedAgentId(null);
                }
                c.setAssignedAgentName(rs.getString("agent_name"));
                c.setViolationCount(rs.getInt("violation_count"));
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /* ================= DETAILS ================= */

    public Claim getClaimDetails(int id) {
        Claim c = null;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                 con.prepareStatement("SELECT * FROM pkms_view_claim_details WHERE claim_id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                c = new Claim();
                c.setClaimId(id);
                c.setCustomerName(rs.getString("customer_name"));
                c.setClaimType(rs.getString("claim_type"));
                c.setClaimAmount(rs.getBigDecimal("claim_amount"));
                c.setClaimStatus(rs.getString("claim_status"));
                c.setAssignedAgentName(rs.getString("agent_name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return c;
    }

    public List<ClaimUpdate> getClaimTimeline(int id) {
        List<ClaimUpdate> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                 con.prepareStatement(
                     "SELECT * FROM pkms_view_claim_timeline WHERE claim_id=? ORDER BY updated_at DESC")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ClaimUpdate u = new ClaimUpdate();
                u.setStatusBefore(rs.getString("status_before"));
                u.setStatusAfter(rs.getString("status_after"));
                u.setUpdateDescription(rs.getString("update_description"));
                u.setUpdatedBy(rs.getString("updated_by"));
                u.setUpdatedAt(rs.getTimestamp("updated_at"));
                list.add(u);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /* ================= CLOSE CLAIM ================= */

    public void closeClaim(
        int claimId,
        String report,
        BigDecimal compensation,
        String closedBy) throws SQLException {

        String fetchStatus =
            "SELECT claim_status FROM pkms_claims WHERE claim_id = ?";

        String updateClaim =
            "UPDATE pkms_claims SET claim_status='CLOSED', closed_at=GETDATE() WHERE claim_id=?";

        String insertClosure =
            "INSERT INTO pkms_claim_closure " +
            "(claim_id, closure_report, compensation_amount, closed_by) VALUES (?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            String beforeStatus = null;

            try (
                PreparedStatement psFetch = con.prepareStatement(fetchStatus);
                PreparedStatement psUpdate = con.prepareStatement(updateClaim);
                PreparedStatement psInsert = con.prepareStatement(insertClosure)
            ) {

                psFetch.setInt(1, claimId);
                ResultSet rs = psFetch.executeQuery();
                if (rs.next()) beforeStatus = rs.getString(1);

                psUpdate.setInt(1, claimId);
                psUpdate.executeUpdate();

                psInsert.setInt(1, claimId);
                psInsert.setString(2, report);
                psInsert.setBigDecimal(3, compensation);
                psInsert.setString(4, closedBy);
                psInsert.executeUpdate();

                insertTimeline(
                    con,
                    claimId,
                    beforeStatus,
                    "CLOSED",
                    "Claim closed with compensation",
                    closedBy
                );

                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    /* ================= TIMELINE ================= */

    private void insertTimeline(
        Connection con,
        int claimId,
        String beforeStatus,
        String afterStatus,
        String description,
        String updatedBy) throws SQLException {

        String sql =
            "INSERT INTO pkms_claim_updates " +
            "(claim_id, status_before, status_after, update_description, updated_by) " +
            "VALUES (?,?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            ps.setString(2, beforeStatus);
            ps.setString(3, afterStatus);
            ps.setString(4, description);
            ps.setString(5, updatedBy);
            ps.executeUpdate();
        }
    }

    /* ================= UTIL ================= */

    public void markClaimAsOpenIfNew(int claimId) {
        String sql =
            "UPDATE pkms_claims SET claim_status='OPEN' " +
            "WHERE claim_id=? AND claim_status='NEW'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claimId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateClaimStatus(int id, String status, String by) {
        try (Connection con = DBConnection.getConnection();
             CallableStatement cs =
                 con.prepareCall("{CALL pkms_update_claim_status(?,?,?)}")) {

            cs.setInt(1, id);
            cs.setString(2, status);
            cs.setString(3, by);
            cs.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ================= CRUD OPERATIONS ================= */

    public void addClaim(Claim claim) {
        String sql =
            "INSERT INTO pkms_claims " +
            "(policy_number, customer_name, claim_type, claim_amount, claim_status, assigned_agent_id) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, claim.getPolicyNumber());
            ps.setString(2, claim.getCustomerName());
            ps.setString(3, claim.getClaimType());
            ps.setBigDecimal(4, claim.getClaimAmount());
            ps.setString(5, "NEW");
            
            // Handle agent ID - set to null if not assigned (0 means unassigned)
            if (claim.getAssignedAgentId() > 0) {
                ps.setInt(6, claim.getAssignedAgentId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateClaim(Claim claim) {
        String sql =
            "UPDATE pkms_claims SET " +
            "customer_name=?, claim_type=?, claim_amount=?, claim_status=?, assigned_agent_id=? " +
            "WHERE claim_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, claim.getCustomerName());
            ps.setString(2, claim.getClaimType());
            ps.setBigDecimal(3, claim.getClaimAmount());
            ps.setString(4, claim.getClaimStatus());
            
            if (claim.getAssignedAgentId() > 0) {
                ps.setInt(5, claim.getAssignedAgentId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            ps.setInt(6, claim.getClaimId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteClaim(int claimId) {
        String sql = "DELETE FROM pkms_claims WHERE claim_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claimId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
