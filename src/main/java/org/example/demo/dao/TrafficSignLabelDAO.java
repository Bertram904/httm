package org.example.demo.dao;

import org.example.demo.model.TrafficSignLabel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrafficSignLabelDAO {

    public void save(Connection conn, TrafficSignLabel label) throws SQLException {
        String sql = "INSERT INTO tblTrafficSignLabel (id, name, description) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, label.getId());
            ps.setString(2, label.getName());
            ps.setString(3, label.getDescription());
            ps.executeUpdate();
        }
    }

    public List<TrafficSignLabel> getAll(Connection conn) throws SQLException {
        List<TrafficSignLabel> list = new ArrayList<>();
        String sql = "SELECT * FROM tblTrafficSignLabel ORDER BY name";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToLabel(rs));
            }
        }
        return list;
    }

    public TrafficSignLabel getById(Connection conn, String labelId) throws SQLException {
        String sql = "SELECT * FROM tblTrafficSignLabel WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, labelId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToLabel(rs);
                }
            }
        }
        return null;
    }

    private TrafficSignLabel mapRowToLabel(ResultSet rs) throws SQLException {
        TrafficSignLabel l = new TrafficSignLabel();
        l.setId(rs.getString("id"));
        l.setName(rs.getString("name"));
        l.setDescription(rs.getString("description"));
        return l;
    }
}