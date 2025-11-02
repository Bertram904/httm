<%--
  Created by IntelliJ IDEA.
  User: ngotu
  Date: 29/10/2025
  Time: 17:00
  To change this template use File | Settings | File Templates.
--%>
<%@ page import="org.example.demo.model.Admin" contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%
    Admin admin = (Admin) session.getAttribute("admin");

%>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TrafficSignDetection - Manage Samples</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        /* Essential simplified styles (same as previous JSP for consistency) */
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
        .sidebar a.active {
            color: #fff;
            background-color: rgba(255, 255, 255, 0.15);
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
    <a href="${pageContext.request.contextPath}/home"><i class="fas fa-home me-2"></i> Home</a>

    <a class="d-block active" data-bs-toggle="collapse" href="#trafficMenu" role="button" aria-expanded="true" aria-controls="trafficMenu">
        <i class="fas fa-traffic-light me-2"></i> Traffic Sign Manage <i class="fas fa-chevron-down float-end mt-1"></i>
    </a>
    <div class="collapse submenu show" id="trafficMenu">
        <a href="${pageContext.request.contextPath}/sign-sample" class="active"><i class="fas fa-arrow-right me-2"></i> Manage Sample</a>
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
            <span class="text-secondary"><i class="fas fa-user-circle me-1"></i> Tuan Anh Ngo</span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-primary btn-sm">Logout</a>
        </div>
    </div>
</nav>

<div class="main-content">
    <div class="container-fluid">
        <h2 class="mb-4 text-primary">
            <i class="fas fa-table me-2"></i> Traffic Samples Management
        </h2>
        <c:if test="${not empty message}">
            <div class="alert alert-${messageType} alert-dismissible fade show" role="alert">
                    ${message}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <div class="card shadow-sm mb-4">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <a href="${pageContext.request.contextPath}/add-sample" class="btn btn-success me-2">
                            <i class="fas fa-plus me-2"></i> Add New Sample
                        </a>
                    </div>
                    <div class="col-md-4">
                        <div class="input-group">
                            <input type="text" class="form-control" placeholder="Search by ID, Name">
                            <button class="btn btn-outline-secondary" type="button">
                                <i class="fas fa-search"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm">
            <div class="card-header bg-white fw-bold">
                List of Traffic Samples (${empty samples ? 0 : samples.size()})
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover table-striped">
                        <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Image</th>
                            <th scope="col">Sample Name</th>
                            <th scope="col">Date Uploaded</th>
                            <th scope="col" class="text-center">Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${not empty samples}">
                                <c:forEach var="sample" items="${samples}">
                                    <tr>
                                        <th scope="row">${sample.id}</th>
                                        <td style="padding: 10px;">
                                            <img src="${sample.path}" alt="${sample.name}" style="height: 80px; width: 80px; object-fit: cover; border-radius: 4px;"
                                                 onerror="this.onerror=null; this.src='https://placehold.co/80x80/cccccc/333333?text=No+Image';">
                                        </td>
                                        <td>${sample.name}</td>
                                        <td>${sample.createdAt}</td>
                                        <td class="text-center">
                                            <a href="/trafficsign/view?id=${sample.id}" class="btn btn-sm btn-primary me-1" title="View"><i class="fas fa-eye"></i></a>
                                            <button class="btn btn-sm btn-danger" title="Delete"><i class="fas fa-trash-alt"></i></button>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center text-muted">Không có mẫu nào trong cơ sở dữ liệu.</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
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
