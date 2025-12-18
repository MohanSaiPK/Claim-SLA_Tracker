package com.example.dao;

import com.example.model.Workflow;
import com.example.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkflowDAO {

    public void addWorkflowStep(int claimId, int stepId, int agentId) {
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL pkms_add_workflow_step(?, ?, ?)}")) {

            cs.setInt(1, claimId);
            cs.setInt(2, stepId);
            cs.setInt(3, agentId);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void completeStep(int workflowId) {
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL pkms_complete_workflow_step(?)}")) {

            cs.setInt(1, workflowId);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Workflow> getWorkflowByClaim(int claimId) {
        List<Workflow> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT cw.*, ws.step_name " +
                     "FROM pkms_claim_workflow cw " +
                     "JOIN pkms_workflow_steps ws ON cw.step_id = ws.step_id " +
                     "WHERE cw.claim_id = ? ORDER BY ws.step_order")) {

            ps.setInt(1, claimId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Workflow w = new Workflow();
                w.setWorkflowId(rs.getInt("workflow_id"));
                w.setStepName(rs.getString("step_name"));
                w.setStepStatus(rs.getString("step_status"));
                w.setAssignedAgentId(rs.getInt("assigned_to_agent"));

                list.add(w);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    //Workflow Progress-GET
    public List<Workflow> getWorkflowProgress(int claimId) {
    List<Workflow> list = new ArrayList<>();

    String sql = "SELECT * FROM pkms_view_workflow_progress WHERE claim_id = ? ORDER BY step_order";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, claimId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Workflow w = new Workflow();

            w.setWorkflowId(rs.getInt("workflow_id"));
            w.setClaimId(rs.getInt("claim_id"));
            w.setStepName(rs.getString("step_name"));
            w.setStepStatus(rs.getString("step_status"));
            w.setAssignedAgentId(rs.getInt("assigned_agent_id"));
            w.setStartedAt(rs.getTimestamp("started_at"));
            w.setCompletedAt(rs.getTimestamp("completed_at"));

            list.add(w);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}

}
