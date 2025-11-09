package org.example.demo.model;

// Dau tien phai khoanh vung cai cho co bien bao/sau do cat tung bien bao ra roi gan nhan

public class Admin {
    private String id;
    private String username;
    private String password;
    private String fullName;

    public Admin() {};

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
