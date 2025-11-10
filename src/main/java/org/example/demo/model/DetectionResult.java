package org.example.demo.model;

public class DetectionResult {
    private String id;
    private float xCenter;
    private float yCenter;
    private float width;
    private float height;
    private String labelName; // Luôn là 'traffic_sign'
    private String tblTrafficSignSampleId; // FK tới Ảnh gốc

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public float getxCenter() { return xCenter; }
    public void setxCenter(float xCenter) { this.xCenter = xCenter; }

    public float getyCenter() { return yCenter; }
    public void setyCenter(float yCenter) { this.yCenter = yCenter; }

    public float getWidth() { return width; }
    public void setWidth(float width) { this.width = width; }

    public float getHeight() { return height; }
    public void setHeight(float height) { this.height = height; }

    public String getLabelName() { return labelName; }
    public void setLabelName(String labelName) { this.labelName = labelName; }

    public String getTblTrafficSignSampleId() { return tblTrafficSignSampleId; }
    public void setTblTrafficSignSampleId(String tblTrafficSignSampleId) { this.tblTrafficSignSampleId = tblTrafficSignSampleId; }
}