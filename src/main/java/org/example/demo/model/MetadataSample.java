package org.example.demo.model;

import java.util.List;

public class MetadataSample {
    private String fileName;
    private String localPath;
    private Admin admin;
    private List<PositionSignLabel> pLabels;

    public MetadataSample() {};

    public MetadataSample(String fileName, String localPath, Admin admin, List<PositionSignLabel> pLabels) {
        this.fileName = fileName;
        this.localPath = localPath;
        this.admin = admin;
        this.pLabels = pLabels;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public List<PositionSignLabel> getpLabels() {
        return pLabels;
    }

    public void setpLabels(List<PositionSignLabel> pLabels) {
        this.pLabels = pLabels;
    }
}
