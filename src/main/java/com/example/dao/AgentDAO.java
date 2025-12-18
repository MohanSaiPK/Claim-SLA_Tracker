package com.example.dao;

import com.example.model.Agent;
import com.example.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AgentDAO {

    public int addAgent(Agent agent) {
        int id = -1;

        try (Connection conn = DBConnection.getConnection();
                CallableStatement cs = conn.prepareCall("{CALL pkms_add_agent(?, ?, ?)}")) {

            cs.setString(1, agent.getAgentName());
            cs.setString(2, agent.getEmail());
            cs.setString(3, agent.getPhone());

            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                id = rs.getInt("agent_id");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public List<Agent> getAllAgents() {
        List<Agent> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM pkms_agents where is_active=1");) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Agent a = new Agent();
                a.setAgentId(rs.getInt("agent_id"));
                a.setAgentName(rs.getString("agent_name"));
                a.setEmail(rs.getString("email"));
                a.setPhone(rs.getString("phone"));

                list.add(a);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // AgentPerformance-GET
    public List<Agent> getAgentPerformance() {
        List<Agent> list = new ArrayList<>();

        String sql = "SELECT * FROM pkms_view_agent_performance";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Agent a = new Agent();
                a.setAgentId(rs.getInt("agent_id"));
                a.setAgentName(rs.getString("agent_name"));
                a.setEmail(rs.getString("email"));
                a.setPhone(rs.getString("phone"));   // ✅ THIS WAS MISSING
                a.setTotalClaims(rs.getInt("total_claims"));
                a.setOpenClaims(rs.getInt("open_claims"));
                a.setViolationsHandled(rs.getInt("violations_handled"));

                list.add(a);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateAgent(Agent agent) {
        String sql = "UPDATE pkms_agents SET agent_name=?, email=?, phone=? WHERE agent_id=?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, agent.getAgentName());
            ps.setString(2, agent.getEmail());
            ps.setString(3, agent.getPhone());
            ps.setInt(4, agent.getAgentId());
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteAgent(int agentId) {

        String sql = "UPDATE pkms_agents SET is_active = 0 WHERE agent_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, agentId);
            int rows = ps.executeUpdate();
            System.out.println("Agent rows deleted = " + rows);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
