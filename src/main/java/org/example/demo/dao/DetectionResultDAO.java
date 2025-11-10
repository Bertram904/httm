package org.example.demo.dao;

import org.example.demo.model.DetectionResult;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetectionResultDAO {

    public void save(Connection conn, DetectionResult result) throws SQLException {
        String sql = "INSERT INTO tblDetectionResult (id, xCenter, yCenter, width, height, labelName, tblTrafficSignSampleId) VALUES (?, ?, ?, ?, ?, ?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, result.getId());
            ps.setFloat(2, result.getxCenter());
            ps.setFloat(3, result.getyCenter());
            ps.setFloat(4, result.getWidth());
            ps.setFloat(5, result.getHeight());
            ps.setString(6, result.getLabelName());
            ps.setString(7, result.getTblTrafficSignSampleId());
            ps.executeUpdate();
        }
    }

    public List<DetectionResult> getBySampleId(Connection conn, String sampleId) throws SQLException {
        List<DetectionResult> list = new ArrayList<>();
        String sql = "SELECT * FROM tblDetectionResult WHERE tblTrafficSignSampleId = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sampleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToDetectionResult(rs));
                }
            }
        }
        return list;
    }

    public int getNextIdNumber(Connection conn, String prefix) throws SQLException {
        String sql = "SELECT id FROM tblDetectionResult WHERE id LIKE ? ORDER BY id DESC LIMIT 1";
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

    private DetectionResult mapRowToDetectionResult(ResultSet rs) throws SQLException {
        DetectionResult r = new DetectionResult();
        r.setId(rs.getString("id"));
        r.setxCenter(rs.getFloat("xCenter"));
        r.setyCenter(rs.getFloat("yCenter"));
        r.setWidth(rs.getFloat("width"));
        r.setHeight(rs.getFloat("height"));
        r.setLabelName(rs.getString("labelName"));
        r.setTblTrafficSignSampleId(rs.getString("tblTrafficSignSampleId"));
        return r;
    }
}