package org.example.demo.dao;

import org.example.demo.model.TrafficSignSample;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrafficSignSampleDAO {

    public void save(Connection conn, TrafficSignSample sample) throws SQLException {
        String sql = "INSERT INTO tblTrafficSignSample (id, name, path, createdAt, tblTrafficSignDatasetId) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sample.getId());
            ps.setString(2, sample.getName());
            ps.setString(3, sample.getPath());
            ps.setTimestamp(4, new Timestamp(sample.getCreatedAt().getTime()));
            ps.setString(5, sample.getTblTrafficSignDatasetId());
            ps.executeUpdate();
        }
    }

    public List<TrafficSignSample> getByDatasetId(Connection conn, String datasetId) throws SQLException {
        List<TrafficSignSample> list = new ArrayList<>();
        String sql = "SELECT * FROM tblTrafficSignSample WHERE tblTrafficSignDatasetId = ? ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, datasetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSample(rs));
                }
            }
        }
        return list;
    }

    public int getNextIdNumber(Connection conn, String prefix) throws SQLException {
        String sql = "SELECT id FROM tblTrafficSignSample WHERE id LIKE ? ORDER BY id DESC LIMIT 1";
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

    private TrafficSignSample mapRowToSample(ResultSet rs) throws SQLException {
        TrafficSignSample s = new TrafficSignSample();
        s.setId(rs.getString("id"));
        s.setName(rs.getString("name"));
        s.setPath(rs.getString("path"));
        s.setCreatedAt(rs.getTimestamp("createdAt"));
        s.setTblTrafficSignDatasetId(rs.getString("tblTrafficSignDatasetId"));
        return s;
    }
}