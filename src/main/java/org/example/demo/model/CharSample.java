package org.example.demo.model;

import java.util.Date;
import java.util.List;

public class CharSample {
    private String id;
    private String name;
    private String path;
    private Date createdAt;
    private Admin admin;
    private List<PositionCharLabel> pLables;

    public CharSample() {};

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

    public List<PositionCharLabel> getpLables() {
        return pLables;
    }

    public void setpLables(List<PositionCharLabel> pLables) {
        this.pLables = pLables;
    }
}
