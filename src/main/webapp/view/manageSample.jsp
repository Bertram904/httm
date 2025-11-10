<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Manage Dataset - ${dataset.name}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        /* CSS Giao diện (Lấy từ file cũ của bạn) */
        body { font-family: sans-serif; background-color: #f8f9fa; min-height: 100vh; }
        .sidebar { width: 250px; height: 100vh; position: fixed; top: 0; left: 0; background-color: #116bc5; color: #fff; padding-top: 20px; z-index: 1000; overflow-y: auto; }
        .sidebar a { color: rgba(255, 255, 255, 0.8); text-decoration: none; display: block; padding: 10px 20px; transition: all 0.2s; }
        .sidebar a:hover, .sidebar a.active { color: #fff; background-color: rgb(144, 144, 152); }
        .sidebar .submenu a { padding-left: 40px; }
        .main-content { margin-left: 250px; padding: 20px; }
        .navbar-custom { margin-left: 250px; background-color: #ffffff; border-bottom: 1px solid #e9ecef; }
        @media (max-width: 768px) { .sidebar { width: 0; } .main-content, .navbar-custom { margin-left: 0; } }
        /* CSS Cho thông báo */
        .message.success { background-color: #d4edda; color: #155724; border: 1px solid #c3e6cb; padding: 10px; margin-bottom: 15px; border-radius: 5px; }
        .message.error { background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; padding: 10px; margin-bottom: 15px; border-radius: 5px; }
        /* CSS Cho Lưới ảnh */
        .image-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 15px; }
        .image-card { border: 1px solid #ddd; border-radius: 5px; padding: 10px; text-align: center; background-color: #fff; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
        .image-card img { max-width: 100%; height: 150px; object-fit: contain; background-color: #eee; border-radius: 4px; margin-bottom: 10px; }
        .image-card p { font-size: 12px; color: #555; word-break: break-all; margin: 5px 0; height: 30px; }
        .image-card .label-form { display: flex; gap: 5px; }
        .image-card .label-form select { flex-grow: 1; padding: 5px; }
        .image-card .label-form button { padding: 5px 10px; font-size: 14px; }
        .image-card .labeled { font-weight: bold; }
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
        <a href="${pageContext.request.contextPath}/app/labels"><i class="fas fa-arrow-right me-2"></i> Classification Labels</a>
    </div>
</div>

<nav class="navbar navbar-expand-lg navbar-light navbar-custom py-3">
    <div class="container-fluid">
        <span class="navbar-brand mb-0 h1"><i class="fas fa-shield-alt me-2"></i> TrafficSignDetection</span>
        <div class="ms-auto d-flex align-items-center gap-3">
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

        <h2 class="mb-4 text-primary">
            <i class="fas fa-tasks me-2"></i> Quản lý Gán nhãn
        </h2>

        <div class="card shadow-sm mb-4">
            <div class="card-body">
                <h5 class="card-title">Dataset: <span class="fw-bold text-dark">${dataset.name}</span> <span class="text-muted">(${dataset.id})</span></h5>
                <p class="card-text">
                    Còn lại <strong>${unlabeledSamples.size()}</strong> ảnh chưa gán nhãn.
                    Đã gán <strong>${labeledSamples.size()}</strong> ảnh.
                </p>
                <c:if test="${empty classificationLabels}">
                    <div class="alert alert-warning">
                        Chưa có nhãn Classification. <a href="${pageContext.request.contextPath}/app/labels">Thêm nhãn ngay</a>.
                    </div>
                </c:if>
            </div>
        </div>

        <div class="card shadow-sm mb-4">
            <div class="card-header bg-white fw-bold">
                <i class="fas fa-edit me-2"></i> Ảnh cần gán nhãn (${unlabeledSamples.size()})
            </div>
            <div class="card-body">
                <div class="image-grid">
                    <c:choose>
                        <c:when test="${not empty unlabeledSamples}">
                            <c:forEach var="sample" items="${unlabeledSamples}">
                                <div class="image-card">
                                    <img src="${pageContext.request.contextPath}/uploads/${sample.path}" alt="${sample.name}"
                                         onerror="this.onerror=null; this.src='https://placehold.co/150x150/cccccc/333333?text=No+Image';">
                                    <p>${sample.name}</p>

                                    <form class="label-form" action="${pageContext.request.contextPath}/app/label" method="POST">
                                        <input type="hidden" name="classificationId" value="${sample.id}">
                                        <input type="hidden" name="datasetId" value="${dataset.id}">
                                        <select name="labelId" class="form-select form-select-sm" required>
                                            <option value="">-- Chọn nhãn --</option>
                                            <c:forEach var="label" items="${classificationLabels}">
                                                <option value="${label.id}">${label.name}</option>
                                            </c:forEach>
                                        </select>
                                        <button type="submit" class="btn btn-sm btn-success" title="Lưu"><i class="fas fa-save"></i></button>
                                    </form>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center text-muted p-3">Tất cả ảnh đã được gán nhãn!</div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <div class="card shadow-sm">
            <div class="card-header bg-white fw-bold">
                <i class="fas fa-check-circle me-2"></i> Ảnh đã gán nhãn (${labeledSamples.size()})
            </div>
            <div class="card-body">
                <div class="image-grid">
                    <c:choose>
                        <c:when test="${not empty labeledSamples}">
                            <c:forEach var="sample" items="${labeledSamples}">
                                <c:set var="label" value="${labelMap.get(sample.tblTrafficSignLabelId)}" />
                                <div class="image-card">
                                    <img src="${pageContext.request.contextPath}/uploads/${sample.path}" alt="${sample.name}"
                                         onerror="this.onerror=null; this.src='https://placehold.co/150x150/cccccc/333333?text=No+Image';">
                                    <p>${sample.name}</p>
                                    <span class="badge bg-success labeled">
                                        <c:if test="${not empty label}">${label.name}</c:if>
                                        <c:if test="${empty label}">Nhãn không xác định</c:if>
                                    </span>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center text-muted p-3">Chưa có ảnh nào được gán nhãn.</div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>