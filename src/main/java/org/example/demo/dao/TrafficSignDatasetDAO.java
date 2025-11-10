package org.example.demo.dao;

import org.example.demo.model.TrafficSignDataset;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrafficSignDatasetDAO {

    public void save(Connection conn, TrafficSignDataset dataset) throws SQLException {
        String sql = "INSERT INTO tblTrafficSignDataset (id, name, description, createdAt) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dataset.getId());
            ps.setString(2, dataset.getName());
            ps.setString(3, dataset.getDescription());
            ps.setTimestamp(4, new Timestamp(dataset.getCreatedAt().getTime()));
            ps.executeUpdate();
        }
    }

    public List<TrafficSignDataset> getAll(Connection conn) throws SQLException {
        List<TrafficSignDataset> list = new ArrayList<>();
        String sql = "SELECT * FROM tblTrafficSignDataset";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToDataset(rs));
            }
        }
        return list;
    }

    public TrafficSignDataset getById(Connection conn, String id) throws SQLException {
        String sql = "SELECT * FROM tblTrafficSignDataset WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToDataset(rs);
                }
            }
        }
        return null;
    }

    public int getNextIdNumber(Connection conn, String prefix) throws SQLException {
        String sql = "SELECT id FROM tblTrafficSignDataset WHERE id LIKE ? ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastId = rs.getString("id");
                    return Integer.parseInt(lastId.substring(prefix.length())) + 1;
                }
            }
        }
        return 1;
    }

    private TrafficSignDataset mapRowToDataset(ResultSet rs) throws SQLException {
        TrafficSignDataset d = new TrafficSignDataset();
        d.setId(rs.getString("id"));
        d.setName(rs.getString("name"));
        d.setDescription(rs.getString("description"));
        d.setCreatedAt(rs.getTimestamp("createdAt"));
        return d;
    }
}