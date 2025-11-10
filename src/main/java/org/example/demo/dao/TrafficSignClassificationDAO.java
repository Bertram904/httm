package org.example.demo.dao;

import org.example.demo.model.TrafficSignClassification;
import org.example.demo.model.TrafficSignLabel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrafficSignClassificationDAO {

    public void save(Connection conn, TrafficSignClassification cls) throws SQLException {
        String sql = "INSERT INTO tblTrafficSignClassification (id, name, path, createdAt, tblTrafficSignLabelId, detectionId, sourceSampleId) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cls.getId());
            ps.setString(2, cls.getName());
            ps.setString(3, cls.getPath());
            ps.setTimestamp(4, new Timestamp(cls.getCreatedAt().getTime()));
            ps.setString(5, cls.getTblTrafficSignLabelId());
            ps.setString(6, cls.getDetectionId());
            ps.setString(7, cls.getSourceSampleId());
            ps.executeUpdate();
        }
    }

    // Cập nhật nhãn cho ảnh crop (Giai đoạn 3)
    public void updateLabel(Connection conn, String classificationId, String labelId) throws SQLException {
        String sql = "UPDATE tblTrafficSignClassification SET tblTrafficSignLabelId = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, labelId);
            ps.setString(2, classificationId);
            ps.executeUpdate();
        }
    }

    // Lấy ảnh crop theo dataset gốc VÀ trạng thái gán nhãn
    // (Rất quan trọng cho trang manage.jsp)
    public List<TrafficSignClassification> getByLabelStatus(Connection conn, String sourceDatasetId, boolean isLabeled) throws SQLException {
        List<TrafficSignClassification> list = new ArrayList<>();

        // Phải JOIN qua tblTrafficSignSample để lọc theo sourceDatasetId
        String sql = "SELECT cl.* FROM tblTrafficSignClassification cl " +
                "JOIN tblTrafficSignSample s ON cl.sourceSampleId = s.id " +
                "WHERE s.tblTrafficSignDatasetId = ? AND cl.tblTrafficSignLabelId " + (isLabeled ? "IS NOT NULL" : "IS NULL") +
                " ORDER BY cl.name";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sourceDatasetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToClassification(rs));
                }
            }
        }
        return list;
    }

    public TrafficSignClassification getByDetectionId(Connection conn, String detectionId) throws SQLException {
        String sql = "SELECT * FROM tblTrafficSignClassification WHERE detection_id = ? LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, detectionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToClassification(rs);
                }
            }
        }
        return null; // Trả về null nếu không tìm thấy
    }

    public int getNextIdNumber(Connection conn, String prefix) throws SQLException {
        String sql = "SELECT id FROM tblTrafficSignClassification WHERE id LIKE ? ORDER BY id DESC LIMIT 1";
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

    private TrafficSignClassification mapRowToClassification(ResultSet rs) throws SQLException {
        TrafficSignClassification c = new TrafficSignClassification();
        c.setId(rs.getString("id"));
        c.setName(rs.getString("name"));
        c.setPath(rs.getString("path"));
        c.setCreatedAt(rs.getTimestamp("createdAt"));
        c.setTblTrafficSignLabelId(rs.getString("tblTrafficSignLabelId"));
        c.setDetectionId(rs.getString("detectionId"));
        c.setSourceSampleId(rs.getString("sourceSampleId"));
        return c;
    }
}