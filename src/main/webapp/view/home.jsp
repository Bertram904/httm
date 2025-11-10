<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ page import="java.util.List" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TrafficSignDetection - Data Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        /* CSS CỦA BẠN (Đã chỉnh sửa nhẹ để fix lỗi hiển thị) */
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
        /* Style cho thông báo */
        .message.success {
            background-color: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
            padding: 10px;
            margin-bottom: 15px;
            border-radius: 5px;
        }
        .message.error {
            background-color: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
            padding: 10px;
            margin-bottom: 15px;
            border-radius: 5px;
        }
    </style>
</head>
<body>

<div class="sidebar">
    <h4 class="px-3 mb-4 text-uppercase fw-bold">Manage</h4>

    <a href="${pageContext.request.contextPath}/app/home"><i class="fas fa-home me-2"></i> Home</a>

    <a class="d-block" data-bs-toggle="collapse" href="#trafficMenu" role="button" aria-expanded="true" aria-controls="trafficMenu">
        <i class="fas fa-database me-2"></i> Data Workflow <i class="fas fa-chevron-down float-end mt-1"></i>
    </a>
    <div class="collapse submenu show" id="trafficMenu">
        <a href="${pageContext.request.contextPath}/app/home"><i class="fas fa-arrow-right me-2"></i> Upload & Create</a>
        <a href="${pageContext.request.contextPath}/app/labels"><i class="fas fa-arrow-right me-2"></i> Classification Labels</a>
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

        <h1 class="mb-4">Management Dashboard</h1>

        <div class="card shadow-sm mb-4">
            <div class="card-body">
                <h2 class="card-title h4"><i class="fas fa-upload me-2"></i> Giai đoạn 1: Upload Detection Data</h2>
                <form action="${pageContext.request.contextPath}/app/upload" method="POST" enctype="multipart/form-data">
                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="datasetName" class="form-label">Tên Dataset Mới:</label>
                            <input type="text" id="datasetName" name="datasetName" class="form-control" required>
                        </div>
                        <div class="col-md-4 mb-3">
                            <label for="zipFile" class="form-label">File (.zip):</label>
                            <input type="file" id="zipFile" name="zipFile" class="form-control" accept=".zip" required>
                        </div>
                        <div class="col-md-4 d-flex align-items-end mb-3">
                            <button type="submit" class="btn btn-primary w-100">Upload Data</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>

        <div class="card shadow-sm mb-4">
            <div class="card-body">
                <h2 class="card-title h4"><i class="fas fa-crop-alt me-2"></i> Giai đoạn 2: Tạo Classification Data (Crop ảnh)</h2>
                <form action="${pageContext.request.contextPath}/app/generate" method="POST">
                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="detectionDatasetId" class="form-label">Chọn Dataset gốc:</label>
                            <select id="detectionDatasetId" name="detectionDatasetId" class="form-select" required>
                                <option value="">-- Chọn Dataset --</option>
                                <c:forEach var="ds" items="${detectionDatasets}">
                                    <option value="${ds.id}">${ds.name} (${ds.id})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4 mb-3">
                            <label for="classificationDatasetName" class="form-label">Tên Classification Dataset mới:</label>
                            <input type="text" id="classificationDatasetName" name="classificationDatasetName" class="form-control" required>
                        </div>
                        <div class="col-md-4 d-flex align-items-end mb-3">
                            <button type="submit" class="btn btn-success w-100">Tạo Dataset</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>

        <h2 class="mb-3"><i class="fas fa-list-alt me-2"></i> Danh sách Dataset</h2>
        <ul class="list-group">
            <c:forEach var="ds" items="${allDatasets}">
                <li class="list-group-item d-flex justify-content-between align-items-center">
                    <div>
                        <span class="fw-bold">${ds.name}</span> <span class="text-muted">(${ds.id})</span>
                        <small class="ms-3 text-secondary">Tạo lúc: ${ds.createdAt}</small>
                    </div>
                    <a href="${pageContext.request.contextPath}/app/manage?datasetId=${ds.id}" class="btn btn-sm btn-outline-primary">
                        <i class="fas fa-eye me-1"></i> Xem & Quản lý
                    </a>
                </li>
            </c:forEach>
        </ul>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>