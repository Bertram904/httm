package org.example.demo.model;

import java.util.List;

public class TrafficSignDataset {
    private String id;
    private String name;
    private String localPath;
    private String cloudPath;
    private boolean isUpdated;
    private List<TrafficSignSample> samples;

    public TrafficSignDataset() {};

    public String getCloudPath() {
        return cloudPath;
    }

    public void setCloudPath(String cloudPath) {
        this.cloudPath = cloudPath;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isUpdated() {
        return isUpdated;
    }

    public void setIsUpdated(boolean updated) {
        isUpdated = updated;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<TrafficSignSample> getSamples() {
        return samples;
    }

    public void setSamples(List<TrafficSignSample> samples) {
        this.samples = samples;
    }
}
