<%--
  Created by IntelliJ IDEA.
  User: ngotu
  Date: 29/10/2025
  Time: 17:00
  To change this template use File | Settings | File Templates.
--%>
<%@ page import="org.example.demo.model.Admin"  contentType="text/html;charset=UTF-8" language="java" %>
<%
    Admin admin = (Admin) session.getAttribute("admin");
%>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TrafficSignDetection - Upload Labeled Dataset</title>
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

        .file-upload-box {
            border: 2px dashed #007bff;
            padding: 40px 20px;
            text-align: center;
            cursor: pointer;
            border-radius: 8px;
            transition: background-color 0.3s, border-color 0.3s;
            background-color: #e9f5ff;
        }
        .file-upload-box:hover {
            background-color: #d6eaff;
        }
        .file-info {
            margin-top: 15px;
            padding: 10px;
            background-color: #fff;
            border: 1px solid #ced4da;
            border-radius: 4px;
            display: none;
            font-weight: bold;
        }

        #structurePreview {
            display: none;
        }
        .structure-tree {
            background-color: #f8f9fa;
            border: 1px solid #e0e0e0;
            border-radius: 5px;
            padding: 15px;
            font-family: 'Courier New', Courier, monospace;
        }
        .structure-tree ul {
            list-style-type: none;
            padding-left: 20px;
        }
        .structure-tree li {
            margin-top: 5px;
        }
        .structure-tree .fas {
            margin-right: 8px;
        }
    </style>
</head>
<body>
<div class="sidebar">
    <h4 class="px-3 mb-4 text-uppercase fw-bold">Manage</h4>
    <a href="${pageContext.request.contextPath}/home"><i class="fas fa-home me-2"></i> Home</a>

    <a class="d-block" data-bs-toggle="collapse" href="#trafficMenu" role="button" aria-expanded="true" aria-controls="trafficMenu">
        <i class="fas fa-traffic-light me-2"></i> Traffic Sign Manage <i class="fas fa-chevron-down float-end mt-1"></i>
    </a>
    <div class="collapse submenu show" id="trafficMenu">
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
            <span class="text-secondary"><i class="fas fa-user-circle me-1"></i> <%= admin.getFullName() %></span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-primary btn-sm">Logout</a>
        </div>
    </div>
</nav>

<div class="main-content">
    <div class="container-fluid">
        <h2 class="mb-4 text-primary">
            <i class="fas fa-cloud-upload-alt me-2"></i> Upload Labeled Dataset
        </h2>

        <div class="card shadow-lg">
            <div class="card-body">
                <form id="uploadDatasetForm" action="${pageContext.request.contextPath}/save" method="POST" enctype="multipart/form-data" onsubmit="handleFormSubmission(event)">

                    <div class="alert alert-info" role="alert">
                        <h5 class="alert-heading"><i class="fas fa-info-circle me-2"></i> Important!</h5>
                        <p>Please label by LabelImg and ensure the output format is YOLO (.txt)</p>
                        <hr>
                    </div>

                    <div class="mb-4">
                        <label class="form-label fw-bold d-block">1. Select .zip file to upload</label>
                        <input type="file" id="zipFile" name="zipFile" class="d-none" accept=".zip" required onchange="previewFile(event)">

                        <div class="file-upload-box" onclick="document.getElementById('zipFile').click()">
                            <i class="fas fa-file-archive fa-3x text-primary mb-3"></i>
                            <h5 class="text-primary mb-1">Upload .zip file here</h5>
                            <small class="text-muted">Only .zip file format is accepted</small>
                        </div>

                        <div id="fileInfo" class="file-info">
                            <i class="fas fa-check-circle text-success me-2"></i>
                            Selected file: <span id="fileNameDisplay"></span>
                        </div>
                    </div>

                    <div id="structurePreview" class="mb-4">
                        <div class="structure-tree">
                            <p class="mb-2"><i class="text-primary"></i> <strong></strong></p>
                            <ul>
                                <li>
                                    <i class="fas fa-folder text-warning"></i> <strong></strong>
                                    <ul>

                                    </ul>
                                </li>
                            </ul>
                            <hr class="my-2">
                            <div class="text-success fw-bold">
                                <i class="fas fa-check me-2"></i>
                            </div>
                        </div>
                    </div>

                    <div id="processingIndicator" class="mb-3 mt-4" style="display:none;">
                        <h6 class="text-primary fw-bold"><i class="fas fa-spinner fa-spin me-2"></i> Processing Dataset... Please wait.</h6>
                        <div class="progress" role="progressbar" aria-valuenow="100" aria-valuemin="0" aria-valuemax="100" style="height: 20px;">
                            <div class="progress-bar progress-bar-striped progress-bar-animated bg-primary" style="width: 100%"></div>
                        </div>
                        <small class="text-muted mt-1 d-block">This may take several minutes depending on the file size (Cloud Upload and DB Transaction in progress).</small>
                    </div>

                    <div class="d-flex justify-content-end gap-2 pt-3 border-top">
                        <a id="cancelButton" href="${pageContext.request.contextPath}/sign-sample" class="btn btn-secondary">
                            <i class="fas fa-times me-2"></i> Cancel
                        </a>
                        <button id="submitButton" type="submit" class="btn btn-success">
                            <i class="fas fa-cloud-upload-alt me-2"></i> Upload and Save
                        </button>
                    </div>
                </form>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
    function previewFile(event) {
        const fileInput = event.target;
        const fileNameDisplay = document.getElementById('fileNameDisplay');
        const fileInfoBox = document.getElementById('fileInfo');
        const structurePreviewBox = document.getElementById('structurePreview');
        const submitButton = document.getElementById('submitButton');

        if (fileInput.files.length > 0) {
            fileNameDisplay.textContent = fileInput.files[0].name;
            fileInfoBox.style.display = 'block';
            structurePreviewBox.style.display = 'block';
            submitButton.disabled = false;
        } else {
            fileInfoBox.style.display = 'none';
            structurePreviewBox.style.display = 'none';
            submitButton.disabled = true;
        }
    }

    function handleFormSubmission(event) {
        const zipFile = document.getElementById('zipFile');
        const submitButton = document.getElementById('submitButton');
        const cancelButton = document.getElementById('cancelButton');
        const processingIndicator = document.getElementById('processingIndicator');

        if (zipFile.files.length === 0) {
            alert("Please select a .zip file before uploading.");
            event.preventDefault();
            return false;
        }

        submitButton.disabled = true;
        submitButton.innerHTML = '<i class="fas fa-cog fa-spin me-2"></i> Processing...';
        cancelButton.disabled = true;
        processingIndicator.style.display = 'block';

        event.target.submit();
    }

    document.addEventListener('DOMContentLoaded', () => {
        document.getElementById('submitButton').disabled = true;
    });
</script>
</body>
</html>
