package org.example.demo.model;

import java.util.Date;

public class TrafficSignSample {
    private String id;
    private String name;
    private String path; // Đường dẫn file gốc
    private Date createdAt;
    private String tblTrafficSignDatasetId; // FK tới Dataset

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getTblTrafficSignDatasetId() { return tblTrafficSignDatasetId; }
    public void setTblTrafficSignDatasetId(String tblTrafficSignDatasetId) { this.tblTrafficSignDatasetId = tblTrafficSignDatasetId; }
}