package org.example.demo.model;

import java.util.Date;
import java.util.List;

public class TrafficSignSample {
    private String id;
    private String name;
    private Date createdAt;
    private String path;
    private Admin admin;
    private List<PositionSignLabel> pLabels;

    public TrafficSignSample() {};

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<PositionSignLabel> getpLabels() {
        return pLabels;
    }

    public void setpLabels(List<PositionSignLabel> pLabels) {
        this.pLabels = pLabels;
    }
}
