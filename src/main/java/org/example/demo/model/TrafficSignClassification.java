package org.example.demo.model;

import java.util.Date;

public class TrafficSignClassification {
    private String id;
    private String name;
    private String path;
    private Date createdAt;
    private String tblTrafficSignLabelId;
    private String detectionId;
    private String sourceSampleId;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getTblTrafficSignLabelId() { return tblTrafficSignLabelId; }
    public void setTblTrafficSignLabelId(String tblTrafficSignLabelId) { this.tblTrafficSignLabelId = tblTrafficSignLabelId; }

    public String getDetectionId() { return detectionId; }
    public void setDetectionId(String detectionId) { this.detectionId = detectionId; }

    public String getSourceSampleId() { return sourceSampleId; }
    public void setSourceSampleId(String sourceSampleId) { this.sourceSampleId = sourceSampleId; }
}