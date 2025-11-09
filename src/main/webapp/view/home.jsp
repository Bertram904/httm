<%--
  Created by IntelliJ IDEA.
  User: ngotu
  Date: 29/10/2025
  Time: 17:00
  To change this template use File | Settings | File Templates.
--%>
<%--
  Created by IntelliJ IDEA.
  User: ngotu
  Date: 25/10/2025
  Time: 23:16
  To change this template use File | Settings | File Templates.
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="org.example.demo.model.Admin" %>
<%
    Admin admin = (Admin)  session.getAttribute("admin");
    if (admin == null) {
        response.sendRedirect(request.getContextPath() + "/view/login.jsp");
        return;
    }
%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TrafficSignDetection - Admin Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            font-family: sans-serif;
            background-color: #f8f9fa;
            min-height: 100vh;
        }

        .sidebar {
            width: 250px;
            height: 100vh;
            position: fixed;
            top: 0;
            left: 0;
            background-color: #116bc5;
            color: #fff;
            padding-top: 20px;
            z-index: 1000;
            overflow-y: auto;
        }

        .sidebar a {
            color: rgba(255, 255, 255, 0.8);
            text-decoration: none;
            display: block;
            padding: 10px 20px;
            transition: all 0.2s;
        }

        .sidebar a:hover {
            color: #fff;
            background-color: rgb(144, 144, 152);
        }

        .sidebar .submenu a {
            padding-left: 40px;
        }

        .main-content {
            margin-left: 250px;
            padding: 20px;
        }

        .navbar-custom {
            margin-left: 250px;
            background-color: #ffffff;
            border-bottom: 1px solid #e9ecef;
        }

        @media (max-width: 768px) {
            .sidebar {
                width: 0;
            }

            .main-content, .navbar-custom {
                margin-left: 0;
            }
        }
    </style>
</head>
<body>

<div class="sidebar">
    <h4 class="px-3 mb-4 text-uppercase fw-bold">Manage</h4>
    <a href="{pageContext.request.contextPath}/home"><i class="fas fa-home me-2"></i> Home</a>

    <a class="d-block" data-bs-toggle="collapse" href="#trafficMenu" role="button" aria-expanded="false" aria-controls="trafficMenu">
        <i class="fas fa-traffic-light me-2"></i> Traffic Sign Manage <i class="fas fa-chevron-down float-end mt-1"></i>
    </a>
    <div class="collapse submenu" id="trafficMenu">
        <a href="${pageContext.request.contextPath}/sign-sample"><i class="fas fa-arrow-right me-2"></i> Manage Sample</a>
    </div>

    <a class="d-block" data-bs-toggle="collapse" href="#charMenu" role="button" aria-expanded="false" aria-controls="charMenu">
        <i class="fas fa-font me-2"></i> Character Manage <i class="fas fa-chevron-down float-end mt-1"></i>
    </a>
    <div class="collapse submenu" id="charMenu">
        <a href="${pageContext.request.contextPath}/char-sample"><i class="fas fa-arrow-right me-2"></i> Manage Sample</a>
    </div>
</div>

<nav class="navbar navbar-expand-lg navbar-light navbar-custom py-3">
    <div class="container-fluid">
        <span class="navbar-brand mb-0 h1"><i class="fas fa-shield-alt me-2"></i> TrafficSignDetection</span>
        <div class="ms-auto d-flex align-items-center gap-3">
            <span class="text-secondary"><i class="fas fa-user-circle me-1"></i><%= admin.getFullName() %></span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-primary btn-sm">Logout</a>
        </div>
    </div>
</nav>

<div class="main-content">
    <div class="container-fluid">
        <div class="card shadow-sm text-center p-5 mt-5">
            <div class="card-body">
                <i class="fas fa-road fa-4x text-primary mb-3"></i>
                <h1 class="card-title display-5 fw-bold text-dark">Welcome to TrafficSignDetection</h1>

                <div class="cta-buttons d-flex gap-3 justify-content-center">
                    <a href="${pageContext.request.contextPath}/sign-sample" class="btn btn-primary btn-lg">
                        <i class="fas fa-traffic-light me-2"></i> Manage Traffic Signs
                    </a>
                    <a href="/character/char-sample" class="btn btn-outline-primary btn-lg">
                        <i class="fas fa-font me-2"></i> Manage Characters
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

