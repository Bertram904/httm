package org.example.demo.dao;

import org.example.demo.model.CharDataset;
import org.example.demo.model.TrafficSignDataset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DatasetDAO {
    public void updateDataset(Connection conn, TrafficSignDataset dataset) throws SQLException {
        String sql = """
        INSERT INTO tblTrafficSignDataset (id, name, localPath, cloudPath, isUpdated)
        VALUES (?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            localPath = VALUES(localPath),
            cloudPath = VALUES(cloudPath),
            isUpdated = VALUES(isUpdated)
    """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dataset.getId());
            ps.setString(2, dataset.getName());
            ps.setString(3, dataset.getLocalPath());
            ps.setString(4, dataset.getCloudPath());
            ps.setBoolean(5, dataset.isUpdated());
            ps.executeUpdate();
        }
    }

    //Char
    public void updateCharDataset(Connection conn, CharDataset dataset) throws SQLException {
        String sql = """
        INSERT INTO tblCharDataset (id, name, localPath, cloudPath, isUpdated)
        VALUES (?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            localPath = VALUES(localPath),
            cloudPath = VALUES(cloudPath),
            isUpdated = VALUES(isUpdated)
    """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dataset.getId());
            ps.setString(2, dataset.getName());
            ps.setString(3, dataset.getLocalPath());
            ps.setString(4, dataset.getCloudPath());
            ps.setBoolean(5, dataset.isUpdated());
            ps.executeUpdate();
        }
    }
}
