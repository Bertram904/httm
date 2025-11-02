package org.example.demo.dao;

import org.example.demo.model.PositionSignLabel;
import org.example.demo.model.TrafficSignLabel;
import org.example.demo.model.TrafficSignSample;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.sql.Connection;

public class LabelDAO {
    public void saveLabel(Connection conn, TrafficSignSample sample) throws SQLException {
        String sql = "INSERT INTO tblPositionSignLabel (id, xCenter, yCenter, width, height, tblTrafficSignLabelId, tblTrafficSignSampleId) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (PositionSignLabel label : sample.getpLabels()) {
                ps.setString(1, label.getId());
                ps.setFloat(2, label.getxCenter());
                ps.setFloat(3, label.getyCenter());
                ps.setFloat(4, label.getWidth());
                ps.setFloat(5, label.getHeight());

                TrafficSignLabel trafficLabel  = new TrafficSignLabel();
                ps.setString(6, trafficLabel.getId());
                ps.setString(7, sample.getId());

                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public int getNextId(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tblPositionSignLabel";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        }
        return 1;
    }
}
