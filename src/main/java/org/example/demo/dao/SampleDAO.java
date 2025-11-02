package org.example.demo.dao;

import org.example.demo.model.Admin;
import org.example.demo.model.PositionSignLabel;
import org.example.demo.model.TrafficSignLabel;
import org.example.demo.model.TrafficSignSample;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SampleDAO {
    //Lay danh sach cac mauu
    public List<TrafficSignSample> getSamples(Connection conn) throws SQLException {
        String sql = "SELECT " +
                "  s.id, s.name AS fileName, s.path, s.createdAt, s.tblAdminId, " +
                "  GROUP_CONCAT(DISTINCT l.name SEPARATOR ', ') AS labelName " +
                "FROM " +
                "  tblTrafficSignSample s " +
                "LEFT JOIN " +
                "  tblPositionSignLabel p ON s.id = p.tblTrafficSignSampleId " +
                "LEFT JOIN " +
                "  tblTrafficSignLabel l ON p.tblTrafficSignLabelId = l.id " +
                "GROUP BY " +
                "  s.id, s.name, s.path, s.createdAt, s.tblAdminId " +
                "ORDER BY " +
                "  s.createdAt DESC";

        List<TrafficSignSample> samples = new ArrayList<>();
        try (Statement ps = conn.createStatement()) {
            ResultSet rs = ps.executeQuery(sql);
            while (rs.next()) {
                TrafficSignSample sample = new TrafficSignSample();
                sample.setId(rs.getString("id"));

                sample.setName(rs.getString("labelName"));

                sample.setPath(rs.getString("path"));
                sample.setCreatedAt(rs.getTimestamp("createdAt"));
                Admin admin = new Admin();
                admin.setId(rs.getString("tblAdminId"));
                sample.setAdmin(admin);

                samples.add(sample);
            }
        }
        return samples;
    }
    // Luu mau
    public void saveSample(Connection conn, TrafficSignSample sample, String datasetId) throws SQLException {
        if (sample.getpLabels() == null || sample.getpLabels().isEmpty()) {
            System.out.println("⚠️ Không có nhãn cho sample: " + sample.getId());
            return;
        }

        String sql = "INSERT INTO tblTrafficSignSample (id, name, path, createdAt, tblAdminId, tblTrafficSignDatasetId) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sample.getId());
            ps.setString(2, sample.getName());
            ps.setString(3, sample.getPath());
            ps.setTimestamp(4, new Timestamp(sample.getCreatedAt().getTime()));
            ps.setString(5, sample.getAdmin().getId());
            ps.setString(6, datasetId);
            ps.executeUpdate();
        }

        String sql1 = "INSERT INTO tblPositionSignLabel (id, xCenter, yCenter, width, heigh, tblTrafficSignLabelId, tblTrafficSignSampleId) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql1)) {
            for (PositionSignLabel label : sample.getpLabels()) {
                ps.setString(1, UUID.randomUUID().toString());
                ps.setFloat(2, label.getxCenter());
                ps.setFloat(3, label.getyCenter());
                ps.setFloat(4, label.getWidth());
                ps.setFloat(5, label.getHeight());
                ps.setString(6, label.getLabel().getId());
                ps.setString(7, sample.getId());

                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
    public int getNextId(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tblTrafficSignSample";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        }
        return 1;
    }
}
