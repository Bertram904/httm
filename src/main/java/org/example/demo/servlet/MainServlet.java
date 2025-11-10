package org.example.demo.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.example.demo.model.TrafficSignClassification;
import org.example.demo.model.TrafficSignDataset;
import org.example.demo.model.TrafficSignLabel;
import org.example.demo.service.DatasetService;
import org.example.demo.service.FileService;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = "/app/*")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 100,
        maxRequestSize = 1024 * 1024 * 101
)
public class MainServlet extends HttpServlet {

    private DatasetService datasetService;
    private FileService fileService;

    @Override
    public void init() {
        this.datasetService = new DatasetService();
        this.fileService = new FileService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) {
            action = "/home";
        }

        try {
            switch (action) {
                case "/home":
                    showHomePage(req, resp);
                    break;
                case "/labels":
                    showLabelPage(req, resp);
                    break;
                case "/manage":
                    showManagePage(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/app/home");
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "Lỗi tải trang: " + e.getMessage());
            req.getRequestDispatcher("/view/home.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            switch (action) {
                case "/upload":
                    handleUpload(req, resp);
                    break;
                case "/generate":
                    handleGenerate(req, resp);
                    break;
                case "/label":
                    handleLabel(req, resp);
                    break;
                case "/labels/add":
                    handleAddLabel(req, resp);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Xử lý lỗi chung
            req.getSession().setAttribute("errorMessage", "Thao tác thất bại: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/app/home");
        }
    }
    private void showHomePage(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        List<TrafficSignDataset> allDatasets = datasetService.getAllDatasets();
        req.setAttribute("allDatasets", allDatasets);
        req.setAttribute("detectionDatasets", allDatasets);
        RequestDispatcher dispatcher = req.getRequestDispatcher("/view/home.jsp");
        dispatcher.forward(req, resp);
    }

    private void showLabelPage(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        List<TrafficSignLabel> allLabels = datasetService.getAllLabels();
        req.setAttribute("allLabels", allLabels);
        RequestDispatcher dispatcher = req.getRequestDispatcher("/view/labels.jsp");
        dispatcher.forward(req, resp);
    }

    private void showManagePage(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String datasetId = req.getParameter("datasetId");
        if (datasetId == null) throw new Exception("Thiếu Dataset ID.");

        TrafficSignDataset dataset = datasetService.getDatasetById(datasetId);
        List<TrafficSignLabel> classificationLabels = datasetService.getAllLabels();
        List<TrafficSignClassification> unlabeledSamples = datasetService.getUnlabeledSamples(datasetId);
        List<TrafficSignClassification> labeledSamples = datasetService.getLabeledSamples(datasetId);

        Map<String, TrafficSignLabel> labelMap = new HashMap<>();
        for (TrafficSignClassification cls : labeledSamples) {
            if (cls.getTblTrafficSignLabelId() != null && !labelMap.containsKey(cls.getTblTrafficSignLabelId())) {
                labelMap.put(cls.getTblTrafficSignLabelId(), datasetService.getLabelById(cls.getTblTrafficSignLabelId()));
            }
        }

        req.setAttribute("dataset", dataset);
        req.setAttribute("classificationLabels", classificationLabels);
        req.setAttribute("unlabeledSamples", unlabeledSamples);
        req.setAttribute("labeledSamples", labeledSamples);
        req.setAttribute("labelMap", labelMap);

        RequestDispatcher dispatcher = req.getRequestDispatcher("/view/manageSample.jsp");
        dispatcher.forward(req, resp);
    }

    private void handleUpload(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String datasetName = req.getParameter("datasetName");
        Part filePart = req.getPart("zipFile");
        File tempZipFile = null;

        if (filePart == null || filePart.getSize() == 0) throw new Exception("Vui lòng chọn file zip.");
        if (datasetName == null || datasetName.trim().isEmpty()) throw new Exception("Vui lòng nhập tên dataset.");

        try {
            String tempDir = System.getProperty("java.io.tmpdir");
            String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            tempZipFile = new File(tempDir, fileName);

            try (InputStream fileContent = filePart.getInputStream()) {
                Files.copy(fileContent, tempZipFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            String datasetId = datasetService.processDetectionUpload(tempZipFile, datasetName);
            req.getSession().setAttribute("successMessage", "Upload Detection Dataset '" + datasetName + "' (ID: " + datasetId + ") thành công!");
        } finally {
            fileService.cleanUpFile(tempZipFile);
        }
        resp.sendRedirect(req.getContextPath() + "/app/home");
    }

    private void handleGenerate(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String sourceDatasetId = req.getParameter("detectionDatasetId");
        if (sourceDatasetId == null || sourceDatasetId.isEmpty()) throw new Exception("Vui lòng chọn một Dataset gốc.");

        datasetService.generateClassificationDataset(sourceDatasetId);
        req.getSession().setAttribute("successMessage", "Tạo ảnh Classification từ Dataset " + sourceDatasetId + " thành công!");

        resp.sendRedirect(req.getContextPath() + "/app/manageSample?datasetId=" + sourceDatasetId);
    }

    private void handleLabel(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String classificationId = req.getParameter("classificationId");
        String labelId = req.getParameter("labelId");
        String sourceDatasetId = req.getParameter("datasetId"); // Để redirect

        if (classificationId == null || labelId == null || labelId.isEmpty()) throw new Exception("Thiếu thông tin (Ảnh hoặc Nhãn).");

        datasetService.labelClassificationSample(classificationId, labelId);
        req.getSession().setAttribute("successMessage", "Gán nhãn cho ảnh " + classificationId + " thành công!");

        resp.sendRedirect(req.getContextPath() + "/app/manage?datasetId=" + sourceDatasetId);
    }

    private void handleAddLabel(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String labelId = req.getParameter("labelId");
        String labelName = req.getParameter("labelName");
        String labelCode = req.getParameter("labelCode");
        String description = req.getParameter("description");

        datasetService.addLabel(labelId, labelName, labelCode, description);
        req.getSession().setAttribute("successMessage", "Thêm nhãn '" + labelName + "' thành công!");

        resp.sendRedirect(req.getContextPath() + "/app/labels");
    }
}