package org.example.demo.model;

public class PositionCharLabel {
    private String id;
    private float xCenter;
    private float yCenter;
    private float width;
    private float height;
    private CharLabel label;

    public PositionCharLabel() {};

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

    public CharLabel getLabel() {
        return label;
    }

    public void setLabel(CharLabel label) {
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
