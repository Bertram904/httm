<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ page import="org.example.demo.dao.TrafficSignLabelDAO" %>
<%@ page import="org.example.demo.model.TrafficSignLabel" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.demo.dao.DBConnection" %>

<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TrafficSignDetection - Manage Labels</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        /* CSS Giao diện (Giữ nguyên như file home.jsp) */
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

        .sidebar a:hover,
        .sidebar a.active { /* Thêm class active */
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
        /* Style cho thông báo */
        .message.success { background-color: #d4edda; color: #155724; border: 1px solid #c3e6cb; padding: 10px; margin-bottom: 15px; border-radius: 5px; }
        .message.error { background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; padding: 10px; margin-bottom: 15px; border-radius: 5px; }
    </style>
</head>
<body>

<div class="sidebar">
    <h4 class="px-3 mb-4 text-uppercase fw-bold">Manage</h4>

    <a href="${pageContext.request.contextPath}/app/home"><i class="fas fa-home me-2"></i> Home (Datasets)</a>

    <a class="d-block active" data-bs-toggle="collapse" href="#trafficMenu" role="button" aria-expanded="true" aria-controls="trafficMenu">
        <i class="fas fa-database me-2"></i> Data Workflow <i class="fas fa-chevron-down float-end mt-1"></i>
    </a>
    <div class="collapse submenu show" id="trafficMenu">
        <a href="${pageContext.request.contextPath}/app/home"><i class="fas fa-arrow-right me-2"></i> Upload & Create</a>
        <a href="${pageContext.request.contextPath}/app/labels/add" class="active"><i class="fas fa-arrow-right me-2"></i> Classification Labels</a>
    </div>
</div>

<nav class="navbar navbar-expand-lg navbar-light navbar-custom py-3">
    <div class="container-fluid">
        <span class="navbar-brand mb-0 h1"><i class="fas fa-shield-alt me-2"></i> TrafficSignDetection</span>
        <div class="ms-auto d-flex align-items-center gap-3">
            <span class="text-secondary"><i class="fas fa-user-circle me-1"></i> Data Manager</span>
        </div>
    </div>
</nav>

<div class="main-content">
    <div class="container-fluid">
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="message success">${sessionScope.successMessage}</div>
            <c:remove var="successMessage" scope="session" />
        </c:if>
        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="message error">${sessionScope.errorMessage}</div>
            <c:remove var="errorMessage" scope="session" />
        </c:if>

        <h1 class="mb-4">Classification Label Management</h1>

        <div class="card shadow-sm mb-4">
            <div class="card-body">
                <h2 class="card-title h4"><i class="fas fa-plus me-2"></i> Thêm Nhãn Classification Mới</h2>
                <form action="${pageContext.request.contextPath}/app/labels/add" method="POST">
                    <div class="row g-3 align-items-end">
                        <div class="col-md-4">
                            <label for="labelId" class="form-label">ID Nhãn <small class="text-muted">(VD: TS-STOP)</small>:</label>
                            <input type="text" id="labelId" name="labelId" class="form-control" required>
                        </div>
                        <div class="col-md-4">
                            <label for="labelName" class="form-label">Tên Nhãn <small class="text-muted">(VD: Dừng lại)</small>:</label>
                            <input type="text" id="labelName" name="labelName" class="form-control" required>
                        </div>
                        <div class="col-md-4 d-flex align-items-end">
                            <button type="submit" class="btn btn-primary w-100">
                                <i class="fas fa-plus me-1"></i> Thêm Nhãn
                            </button>
                        </div>
                        <div class="col-md-12">
                            <label for="description" class="form-label">Mô tả:</label>
                            <input type="text" id="description" name="description" class="form-control">
                        </div>
                    </div>
                </form>
            </div>
        </div>
        <h2 class="mb-3"><i class="fas fa-list-alt me-2"></i> Danh sách Nhãn Classification</h2>
        <div class="card shadow-sm">
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover table-striped">
                        <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Tên Nhãn</th>
                            <th>Mô tả</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="label" items="${allLabels}">
                            <tr>
                                <td><span class="badge bg-secondary">${label.id}</span></td>
                                <td>${label.name}</td>
                                <td>${label.description}</td>

                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>