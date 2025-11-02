package org.example.demo.service;

import org.example.demo.dao.AdminDAO;
import org.example.demo.dao.DBConnection;
import org.example.demo.model.Admin;
import java.sql.*;

public class AdminService {
    private final AdminDAO adminDAO;
    public AdminService() {
        this.adminDAO = new AdminDAO();
    }

    //Ham xu ly dang nhap
    public Admin checkLogin(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            return adminDAO.checkLogin(conn, username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
