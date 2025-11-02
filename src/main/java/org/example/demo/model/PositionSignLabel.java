package org.example.demo.model;

public class PositionSignLabel {
    private String id;
    private float xCenter;
    private float yCenter;
    private float width;
    private float height;
    private String sampleId;
    private TrafficSignLabel label;

    public String getSampleId() {
        return sampleId;
    }

    public void setSampleId(String sampleId) {
        this.sampleId = sampleId;
    }

    public PositionSignLabel() {};

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public TrafficSignLabel getLabel() {
        return label;
    }

    public void setLabel(TrafficSignLabel label) {
        this.label = label;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getxCenter() {
        return xCenter;
    }

    public void setxCenter(float xCenter) {
        this.xCenter = xCenter;
    }

    public float getyCenter() {
        return yCenter;
    }

    public void setyCenter(float yCenter) {
        this.yCenter = yCenter;
    }
}
